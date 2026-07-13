package com.mitia.web.dto;

import java.time.LocalDate;

public record ProfileRequest(String name, LocalDate birthDate) {
}
