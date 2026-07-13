package com.mitia.llm.fake;

import com.mitia.llm.LlmMessage;
import com.mitia.llm.LlmProvider;
import com.mitia.llm.LlmStreamHandler;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Echoes a canned streaming reply. Activate with {@code mitia.llm.provider=fake}
 * to exercise the chat pipeline without an Anthropic API key.
 */
@Component
@ConditionalOnProperty(name = "mitia.llm.provider", havingValue = "fake")
public class FakeProvider implements LlmProvider {

    @Override
    public void streamChat(String systemPrompt, List<LlmMessage> history, LlmStreamHandler handler) {
        String lastUserMessage = history.isEmpty() ? "" : history.get(history.size() - 1).content();
        String reply = "Ahoy! You said: \"" + lastUserMessage + "\". The sea is calm today, "
                + "and your telos awaits on the horizon.\n\n"
                + "<logbook>[{\"original\": \"" + lastUserMessage.replace("\"", "'")
                + "\", \"corrected\": \"" + lastUserMessage.replace("\"", "'")
                + "\", \"explanation\": \"No corrections needed — this is a fake reply for testing.\"}]</logbook>";

        StringBuilder full = new StringBuilder();
        for (String word : reply.split("(?<=\\s)")) {
            full.append(word);
            handler.onToken(word);
        }
        handler.onComplete(full.toString());
    }
}
