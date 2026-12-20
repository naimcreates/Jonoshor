package com.example.Jonossor.repository;

import com.example.Jonossor.model.Source;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SourceRepository extends JpaRepository<Source, Long> {
    Optional<Source> findByUrl(String url);
    boolean existsByUrl(String url);
    List<Source> findAllByOrderByReliabilityScoreDescNameAsc();
}
