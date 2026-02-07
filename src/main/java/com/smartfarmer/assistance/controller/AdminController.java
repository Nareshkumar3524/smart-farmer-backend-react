package com.smartfarmer.assistance.controller;

import com.smartfarmer.assistance.domain.FarmerIssue.IssueCategory;
import com.smartfarmer.assistance.domain.FarmerIssue.IssueStatus;
import com.smartfarmer.assistance.dto.*;
import com.smartfarmer.assistance.service.IssueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin/Expert", description = "Admin and expert operations")
public class AdminController {

    private final IssueService issueService;

    @GetMapping("/issues")
    @Operation(summary = "Get all issues with filters (Admin/Expert only)")
    public ResponseEntity<PageResponse<IssueResponse>> getAllIssues(
            @RequestParam(required = false) IssueCategory category,
            @RequestParam(required = false) IssueStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageResponse<IssueResponse> response = issueService.getAllIssues(
                category, status, PageRequest.of(page, size));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/issues/{issueId}/response")
    @Operation(summary = "Add expert response to issue")
    public ResponseEntity<IssueResponse> addResponse(
            @PathVariable Long issueId,
            @Valid @RequestBody ExpertResponseRequest request) {

        IssueResponse response = issueService.addExpertResponse(issueId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/issues/{issueId}/status")
    @Operation(summary = "Update issue status")
    public ResponseEntity<IssueResponse> updateStatus(
            @PathVariable Long issueId,
            @Valid @RequestBody UpdateIssueStatusRequest request) {

        IssueResponse response = issueService.updateIssueStatus(issueId, request);
        return ResponseEntity.ok(response);
    }
}
