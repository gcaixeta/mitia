package com.mitia.llm;

/** Callback invoked as an {@link LlmProvider} streams a reply. */
public interface LlmStreamHandler {

    void onToken(String delta);

    void onComplete(String fullText);

    void onError(Throwable error);
}
