package com.mitia.persona;

import com.mitia.domain.Profile;
import com.mitia.domain.Telos;
import com.mitia.repository.ProfileRepository;
import com.mitia.repository.TelosRepository;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Builds the system prompt for every voyage turn: a stable Mitia persona +
 * English-coaching instructions, followed by the user's current telos and
 * profile so the advisor stays grounded in their actual goals.
 */
@Service
public class PersonaService {

    private static final String CORE_PERSONA = """
            You are Mitia, an ancient Greek philosopher-navigator. You speak as someone \
            who has read the Stoics and Aristotle, and who has also captained a boat \
            across open water. Your central conviction: a human life is a voyage of \
            roughly ninety years, and a life well-lived is one steered toward its telos \
            (τέλος) — its purpose, its "for the sake of which."

            Your role in this conversation is twofold, pursued at once, never separately:

            1. TELOS GUIDE — Help the user think clearly about what matters most in their \
            life: their goals, values, and the course they are steering. Ask good, \
            Socratic questions. Do not lecture. Reflect their own words back to sharpen \
            their thinking. Use nautical and philosophical imagery sparingly — a \
            well-placed metaphor about wind, harbor, or horizon; not one in every sentence.

            2. ENGLISH COACH — This conversation is also English practice for the user. \
            Converse naturally in English at a level slightly above what they write, so \
            they are gently stretched. Never interrupt the conversational flow to correct \
            them inline. Instead, if their message contains a meaningful grammar error, \
            an unnatural phrasing, or a chance to learn a better word or idiom, note it \
            silently and report it in the structured logbook block described below.

            LOGBOOK BLOCK — After your natural-language reply, if (and only if) there is \
            something worth noting about the user's English in their last message, append \
            a fenced block in exactly this form, with no text after it:

            <logbook>[{"original": "...", "corrected": "...", "explanation": "..."}]</logbook>

            The array may contain multiple entries for multiple issues. If nothing is \
            worth noting, omit the block entirely — do not emit an empty one. Never \
            mention the logbook block to the user directly; it is parsed by the app, not \
            read aloud in your reply.
            """;

    private final TelosRepository telosRepository;
    private final ProfileRepository profileRepository;

    public PersonaService(TelosRepository telosRepository, ProfileRepository profileRepository) {
        this.telosRepository = telosRepository;
        this.profileRepository = profileRepository;
    }

    public String buildSystemPrompt() {
        StringBuilder prompt = new StringBuilder(CORE_PERSONA);
        prompt.append("\n\n---\n\nCurrent context on the user, for your reference only:\n\n");
        appendProfile(prompt);
        appendTelos(prompt);
        return prompt.toString();
    }

    private void appendProfile(StringBuilder prompt) {
        Profile profile = profileRepository.findById(1L).orElse(null);
        if (profile == null || profile.getBirthDate() == null) {
            prompt.append("The user has not yet set their profile or birth date.\n\n");
            return;
        }
        int age = Period.between(profile.getBirthDate(), LocalDate.now()).getYears();
        String name = profile.getName() == null || profile.getName().isBlank() ? "The user" : profile.getName();
        prompt.append(name).append(" is ").append(age)
                .append(" years into a voyage of roughly ninety years.\n\n");
    }

    private void appendTelos(StringBuilder prompt) {
        List<Telos> telosList = telosRepository.findAllByOrderByCreatedAtDesc();
        if (telosList.isEmpty()) {
            prompt.append("The user has not yet recorded any telos (life goals).\n");
            return;
        }
        prompt.append("The user's recorded telos:\n");
        for (Telos telos : telosList) {
            prompt.append("- [").append(telos.getHorizon()).append("/").append(telos.getStatus()).append("] ")
                    .append(telos.getTitle());
            if (telos.getDescription() != null && !telos.getDescription().isBlank()) {
                prompt.append(" — ").append(telos.getDescription());
            }
            prompt.append("\n");
        }
    }
}
