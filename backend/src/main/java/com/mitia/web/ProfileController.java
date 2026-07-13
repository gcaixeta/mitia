package com.mitia.web;

import com.mitia.domain.Profile;
import com.mitia.repository.ProfileRepository;
import com.mitia.web.dto.ProfileDto;
import com.mitia.web.dto.ProfileRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private static final Long SINGLETON_ID = 1L;

    private final ProfileRepository profileRepository;

    public ProfileController(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @GetMapping
    public ProfileDto get() {
        return ProfileDto.from(profileRepository.findById(SINGLETON_ID).orElseGet(this::newProfile));
    }

    @PutMapping
    public ProfileDto update(@RequestBody ProfileRequest request) {
        Profile profile = profileRepository.findById(SINGLETON_ID).orElseGet(this::newProfile);
        profile.setName(request.name());
        profile.setBirthDate(request.birthDate());
        return ProfileDto.from(profileRepository.save(profile));
    }

    private Profile newProfile() {
        Profile profile = new Profile();
        profile.setId(SINGLETON_ID);
        return profile;
    }
}
