package com.mitia.web.dto;

import com.mitia.domain.Voyage;
import java.time.Instant;

public record VoyageDto(Long id, String title, Instant createdAt) {

    public static VoyageDto from(Voyage voyage) {
        return new VoyageDto(voyage.getId(), voyage.getTitle(), voyage.getCreatedAt());
    }
}
