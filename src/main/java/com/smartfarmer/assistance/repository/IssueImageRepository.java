package com.smartfarmer.assistance.repository;

import com.smartfarmer.assistance.domain.IssueImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueImageRepository extends JpaRepository<IssueImage, Long> {

    List<IssueImage> findByIssueIdOrderByIdAsc(Long issueId);
}
