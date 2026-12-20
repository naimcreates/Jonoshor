package com.example.Jonossor.repository;

import com.example.Jonossor.model.CorrectionEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CorrectionEntryRepository extends JpaRepository<CorrectionEntry, Long> {
    List<CorrectionEntry> findByClaim_IdOrderByCreatedAtDesc(Long claimId);
}
