package com.example.Jonossor.repository;

import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.enums.IssueStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface IssueRepository extends JpaRepository<Issue, Long>, JpaSpecificationExecutor<Issue> {
    List<Issue> findBySubmittedBy_Id(Long userId);
    List<Issue> findByStatus(IssueStatus status);
    long countBySubmittedBy_IdAndCreatedAtAfter(Long userId, LocalDateTime after);
}
