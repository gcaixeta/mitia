package com.mitia.web.dto;

import com.mitia.domain.TelosHorizon;
import com.mitia.domain.TelosStatus;
import jakarta.validation.constraints.NotBlank;

public record TelosRequest(
        @NotBlank String title,
        String description,
        TelosHorizon horizon,
        TelosStatus status) {
}
