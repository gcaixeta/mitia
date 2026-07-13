package com.mitia.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mitia.domain.LogbookEntry;
import com.mitia.domain.Message;
import com.mitia.domain.MessageRole;
import com.mitia.domain.Voyage;
import com.mitia.llm.LlmMessage;
import com.mitia.llm.LlmProvider;
import com.mitia.llm.LlmStreamHandler;
import com.mitia.persona.PersonaService;
import com.mitia.repository.LogbookEntryRepository;
import com.mitia.repository.MessageRepository;
import com.mitia.repository.VoyageRepository;
import com.mitia.web.dto.ChatDoneEvent;
import com.mitia.web.dto.LogbookEntryDto;
import com.mitia.web.dto.MessageDto;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Orchestrates a voyage's chat turn: persist, stream, parse the logbook, persist the reply. */
@Service
public class VoyageService {

    private static final Pattern LOGBOOK_PATTERN =
            Pattern.compile("<logbook>(.*?)</logbook>", Pattern.DOTALL);

    private static final long SSE_TIMEOUT_MS = 10 * 60 * 1000L;

    private final VoyageRepository voyageRepository;
    private final MessageRepository messageRepository;
    private final LogbookEntryRepository logbookEntryRepository;
    private final LlmProvider llmProvider;
    private final PersonaService personaService;
    private final ObjectMapper objectMapper;
    private final ExecutorService streamingExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public VoyageService(
            VoyageRepository voyageRepository,
            MessageRepository messageRepository,
            LogbookEntryRepository logbookEntryRepository,
            LlmProvider llmProvider,
            PersonaService personaService,
            ObjectMapper objectMapper) {
        this.voyageRepository = voyageRepository;
        this.messageRepository = messageRepository;
        this.logbookEntryRepository = logbookEntryRepository;
        this.llmProvider = llmProvider;
        this.personaService = personaService;
        this.objectMapper = objectMapper;
    }

    public SseEmitter streamReply(Long voyageId, String userContent) {
        Voyage voyage = voyageRepository.findById(voyageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Voyage not found"));

        Message userMessage = new Message();
        userMessage.setVoyage(voyage);
        userMessage.setRole(MessageRole.USER);
        userMessage.setContent(userContent);
        messageRepository.save(userMessage);

        List<LlmMessage> history = messageRepository.findByVoyageIdOrderByCreatedAtAsc(voyageId).stream()
                .map(m -> new LlmMessage(m.getRole(), m.getContent()))
                .toList();
        String systemPrompt = personaService.buildSystemPrompt();

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);
        streamingExecutor.execute(() -> llmProvider.streamChat(systemPrompt, history, new LlmStreamHandler() {
            @Override
            public void onToken(String delta) {
                try {
                    emitter.send(SseEmitter.event().name("token").data(delta));
                } catch (IOException e) {
                    // Client likely disconnected; let the stream finish quietly.
                }
            }

            @Override
            public void onComplete(String fullText) {
                try {
                    ChatDoneEvent done = persistReply(voyage, fullText);
                    emitter.send(SseEmitter.event().name("done").data(done));
                    emitter.complete();
                } catch (Exception e) {
                    emitter.completeWithError(e);
                }
            }

            @Override
            public void onError(Throwable error) {
                emitter.completeWithError(error);
            }
        }));

        return emitter;
    }

    private ChatDoneEvent persistReply(Voyage voyage, String fullText) {
        Matcher matcher = LOGBOOK_PATTERN.matcher(fullText);
        List<LogbookNote> notes = new ArrayList<>();
        String visibleText = fullText;
        if (matcher.find()) {
            visibleText = fullText.substring(0, matcher.start()).trim();
            String json = matcher.group(1).trim();
            try {
                LogbookNote[] parsed = objectMapper.readValue(json, LogbookNote[].class);
                notes.addAll(List.of(parsed));
            } catch (IOException e) {
                // Malformed logbook block from the model; keep the reply, skip the notes.
            }
        }

        Message assistantMessage = new Message();
        assistantMessage.setVoyage(voyage);
        assistantMessage.setRole(MessageRole.ASSISTANT);
        assistantMessage.setContent(visibleText);
        messageRepository.save(assistantMessage);

        List<LogbookEntryDto> savedNotes = new ArrayList<>();
        for (LogbookNote note : notes) {
            LogbookEntry entry = new LogbookEntry();
            entry.setVoyage(voyage);
            entry.setOriginal(note.original());
            entry.setCorrected(note.corrected());
            entry.setExplanation(note.explanation());
            logbookEntryRepository.save(entry);
            savedNotes.add(LogbookEntryDto.from(entry));
        }

        return new ChatDoneEvent(MessageDto.from(assistantMessage), savedNotes);
    }
}
