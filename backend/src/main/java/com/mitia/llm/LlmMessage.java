package com.mitia.llm;

import com.mitia.domain.MessageRole;

/** A single turn passed to an {@link LlmProvider}, provider-agnostic. */
public record LlmMessage(MessageRole role, String content) {
}
