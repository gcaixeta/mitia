package com.mitia.repository;

import com.mitia.domain.Telos;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TelosRepository extends JpaRepository<Telos, Long> {
    List<Telos> findAllByOrderByCreatedAtDesc();
}
