package com.mitia.llm.claude;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.models.messages.CacheControlEphemeral;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.RawMessageStreamEvent;
import com.anthropic.models.messages.TextBlockParam;
import com.mitia.domain.MessageRole;
import com.mitia.llm.LlmMessage;
import com.mitia.llm.LlmProvider;
import com.mitia.llm.LlmStreamHandler;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Streams chat completions from the Claude API via the official Java SDK. */
@Component
@ConditionalOnProperty(name = "mitia.llm.provider", havingValue = "claude", matchIfMissing = true)
public class ClaudeProvider implements LlmProvider {

    private final AnthropicClient client = AnthropicOkHttpClient.fromEnv();

    @Value("${mitia.llm.model:claude-opus-4-8}")
    private String model;

    @Value("${mitia.llm.max-tokens:4096}")
    private long maxTokens;

    @Override
    public void streamChat(String systemPrompt, List<LlmMessage> history, LlmStreamHandler handler) {
        MessageCreateParams.Builder builder = MessageCreateParams.builder()
                .model(model)
                .maxTokens(maxTokens)
                .systemOfTextBlockParams(List.of(
                        TextBlockParam.builder()
                                .text(systemPrompt)
                                .cacheControl(CacheControlEphemeral.builder().build())
                                .build()));

        for (LlmMessage message : history) {
            MessageParam.Role role = message.role() == MessageRole.USER
                    ? MessageParam.Role.USER
                    : MessageParam.Role.ASSISTANT;
            builder.addMessage(MessageParam.builder()
                    .role(role)
                    .content(message.content())
                    .build());
        }

        StringBuilder full = new StringBuilder();
        try (StreamResponse<RawMessageStreamEvent> stream = client.messages().createStreaming(builder.build())) {
            stream.stream().forEach(event -> event.contentBlockDelta().ifPresent(delta ->
                    delta.delta().text().ifPresent(textDelta -> {
                        full.append(textDelta.text());
                        handler.onToken(textDelta.text());
                    })));
            handler.onComplete(full.toString());
        } catch (Exception e) {
            handler.onError(e);
        }
    }
}
