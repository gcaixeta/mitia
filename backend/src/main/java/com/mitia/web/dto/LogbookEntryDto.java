package com.mitia.web.dto;

import com.mitia.domain.LogbookEntry;
import java.time.Instant;

public record LogbookEntryDto(
        Long id,
        Long voyageId,
        String original,
        String corrected,
        String explanation,
        Instant createdAt) {

    public static LogbookEntryDto from(LogbookEntry entry) {
        return new LogbookEntryDto(
                entry.getId(),
                entry.getVoyage().getId(),
                entry.getOriginal(),
                entry.getCorrected(),
                entry.getExplanation(),
                entry.getCreatedAt());
    }
}
