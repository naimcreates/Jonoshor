package com.example.Jonossor.repository;

import com.example.Jonossor.model.Claim;
import com.example.Jonossor.model.enums.ClaimStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ClaimRepository extends JpaRepository<Claim, Long>, JpaSpecificationExecutor<Claim> {
    List<Claim> findBySubmittedBy_IdOrderByCreatedAtDesc(Long userId);
    Page<Claim> findByStatusInAndHiddenFalseOrderByCreatedAtAsc(Collection<ClaimStatus> statuses, Pageable pageable);
    List<Claim> findByIssue_IdAndHiddenFalseOrderByCreatedAtDesc(Long issueId);
}
