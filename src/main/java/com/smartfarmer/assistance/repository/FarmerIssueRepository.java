package com.smartfarmer.assistance.repository;

import com.smartfarmer.assistance.domain.FarmerIssue;
import com.smartfarmer.assistance.domain.FarmerIssue.IssueCategory;
import com.smartfarmer.assistance.domain.FarmerIssue.IssueStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FarmerIssueRepository extends JpaRepository<FarmerIssue, Long>, JpaSpecificationExecutor<FarmerIssue> {

    Page<FarmerIssue> findByFarmerId(Long farmerId, Pageable pageable);

    Page<FarmerIssue> findByCategory(IssueCategory category, Pageable pageable);

    Page<FarmerIssue> findByStatus(IssueStatus status, Pageable pageable);

    Page<FarmerIssue> findByCategoryAndStatus(IssueCategory category, IssueStatus status, Pageable pageable);
}
