package com.smartfarmer.assistance.dto;

import com.smartfarmer.assistance.domain.FarmerIssue.IssueCategory;
import com.smartfarmer.assistance.domain.FarmerIssue.IssueStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueResponse {

    private Long id;
    private String title;
    private String description;
    private IssueCategory category;
    private IssueStatus status;
    private Long farmerId;
    private String farmerName;
    private LocalDateTime createdAt;
    private List<String> imagePaths;
    private List<ExpertResponseDto> responses;
}
