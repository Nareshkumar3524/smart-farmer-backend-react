package com.smartfarmer.assistance.repository;

import com.smartfarmer.assistance.domain.ExpertResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpertResponseRepository extends JpaRepository<ExpertResponse, Long> {

    List<ExpertResponse> findByIssueIdOrderByRespondedAtDesc(Long issueId);
}
