package com.mitia.web.dto;

import com.mitia.domain.Message;
import com.mitia.domain.MessageRole;
import java.time.Instant;

public record MessageDto(Long id, MessageRole role, String content, Instant createdAt) {

    public static MessageDto from(Message message) {
        return new MessageDto(message.getId(), message.getRole(), message.getContent(), message.getCreatedAt());
    }
}
