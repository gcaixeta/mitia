package com.mitia.web.dto;

import com.mitia.domain.Telos;
import com.mitia.domain.TelosHorizon;
import com.mitia.domain.TelosStatus;
import java.time.Instant;

public record TelosDto(
        Long id,
        String title,
        String description,
        TelosHorizon horizon,
        TelosStatus status,
        Instant createdAt) {

    public static TelosDto from(Telos telos) {
        return new TelosDto(
                telos.getId(),
                telos.getTitle(),
                telos.getDescription(),
                telos.getHorizon(),
                telos.getStatus(),
                telos.getCreatedAt());
    }
}
