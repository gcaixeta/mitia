package com.mitia.repository;

import com.mitia.domain.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByVoyageIdOrderByCreatedAtAsc(Long voyageId);
}
