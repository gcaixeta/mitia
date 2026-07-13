package com.mitia.repository;

import com.mitia.domain.Voyage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoyageRepository extends JpaRepository<Voyage, Long> {
    List<Voyage> findAllByOrderByCreatedAtDesc();
}
