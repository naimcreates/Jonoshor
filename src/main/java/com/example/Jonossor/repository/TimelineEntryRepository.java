package com.example.Jonossor.repository;

import com.example.Jonossor.model.TimelineEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimelineEntryRepository extends JpaRepository<TimelineEntry, Long> {
    List<TimelineEntry> findByIssue_IdOrderByEntryDateAsc(Long issueId);
}
