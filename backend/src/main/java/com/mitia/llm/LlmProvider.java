package com.mitia.llm;

import java.util.List;

/**
 * Provider-agnostic chat streaming. Swap implementations (Claude, Ollama, ...)
 * behind the {@code mitia.llm.provider} config property without touching callers.
 */
public interface LlmProvider {

    void streamChat(String systemPrompt, List<LlmMessage> history, LlmStreamHandler handler);
}
