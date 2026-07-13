package com.mitia.web;

import com.mitia.repository.LogbookEntryRepository;
import com.mitia.web.dto.LogbookEntryDto;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logbook")
public class LogbookController {

    private final LogbookEntryRepository logbookEntryRepository;

    public LogbookController(LogbookEntryRepository logbookEntryRepository) {
        this.logbookEntryRepository = logbookEntryRepository;
    }

    @GetMapping
    public List<LogbookEntryDto> list(@RequestParam(required = false) Long voyageId) {
        var entries = voyageId == null
                ? logbookEntryRepository.findAllByOrderByCreatedAtDesc()
                : logbookEntryRepository.findByVoyageIdOrderByCreatedAtDesc(voyageId);
        return entries.stream().map(LogbookEntryDto::from).toList();
    }
}
