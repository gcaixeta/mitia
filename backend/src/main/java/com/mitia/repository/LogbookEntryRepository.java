package com.mitia.repository;

import com.mitia.domain.LogbookEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogbookEntryRepository extends JpaRepository<LogbookEntry, Long> {
    List<LogbookEntry> findAllByOrderByCreatedAtDesc();

    List<LogbookEntry> findByVoyageIdOrderByCreatedAtDesc(Long voyageId);
}
