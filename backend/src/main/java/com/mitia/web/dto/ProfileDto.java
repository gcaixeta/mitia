package com.mitia.web.dto;

import com.mitia.domain.Profile;
import java.time.LocalDate;
import java.time.Period;

public record ProfileDto(String name, LocalDate birthDate, Integer age) {

    public static ProfileDto from(Profile profile) {
        Integer age = profile.getBirthDate() == null
                ? null
                : Period.between(profile.getBirthDate(), LocalDate.now()).getYears();
        return new ProfileDto(profile.getName(), profile.getBirthDate(), age);
    }
}
