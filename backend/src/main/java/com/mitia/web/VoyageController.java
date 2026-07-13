package com.mitia.web;

import com.mitia.domain.Voyage;
import com.mitia.repository.MessageRepository;
import com.mitia.repository.VoyageRepository;
import com.mitia.service.VoyageService;
import com.mitia.web.dto.ChatMessageRequest;
import com.mitia.web.dto.MessageDto;
import com.mitia.web.dto.VoyageDto;
import com.mitia.web.dto.VoyageRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/voyages")
public class VoyageController {

    private final VoyageRepository voyageRepository;
    private final MessageRepository messageRepository;
    private final VoyageService voyageService;

    public VoyageController(
            VoyageRepository voyageRepository,
            MessageRepository messageRepository,
            VoyageService voyageService) {
        this.voyageRepository = voyageRepository;
        this.messageRepository = messageRepository;
        this.voyageService = voyageService;
    }

    @GetMapping
    public List<VoyageDto> list() {
        return voyageRepository.findAllByOrderByCreatedAtDesc().stream().map(VoyageDto::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VoyageDto create(@RequestBody(required = false) VoyageRequest request) {
        Voyage voyage = new Voyage();
        String title = request == null ? null : request.title();
        voyage.setTitle(title == null || title.isBlank() ? "New voyage" : title);
        return VoyageDto.from(voyageRepository.save(voyage));
    }

    @GetMapping("/{id}/messages")
    public List<MessageDto> messages(@PathVariable Long id) {
        if (!voyageRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Voyage not found");
        }
        return messageRepository.findByVoyageIdOrderByCreatedAtAsc(id).stream().map(MessageDto::from).toList();
    }

    @PostMapping(value = "/{id}/messages", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sendMessage(@PathVariable Long id, @Valid @RequestBody ChatMessageRequest request) {
        return voyageService.streamReply(id, request.content());
    }
}
