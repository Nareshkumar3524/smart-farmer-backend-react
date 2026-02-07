package com.smartfarmer.assistance.controller;

import com.smartfarmer.assistance.domain.FarmerIssue.IssueCategory;
import com.smartfarmer.assistance.domain.FarmerIssue.IssueStatus;
import com.smartfarmer.assistance.dto.*;
import com.smartfarmer.assistance.service.IssueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/issues")
@RequiredArgsConstructor
@Tag(name = "Issues", description = "Farmer issue management")
public class IssueController {

    private final IssueService issueService;

    @PostMapping(consumes = "multipart/form-data")
    @Operation(summary = "Create new issue (Farmer only)")
    public ResponseEntity<IssueResponse> createIssue(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("category") IssueCategory category,
            @RequestParam(value = "images", required = false) List<MultipartFile> images) {

        CreateIssueRequest request = new CreateIssueRequest(title, description, category);
        IssueResponse response = issueService.createIssue(request, images);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{issueId}/images")
    @Operation(summary = "Add images to existing issue")
    public ResponseEntity<IssueResponse> addImages(
            @PathVariable Long issueId,
            @RequestParam("images") List<MultipartFile> images) {

        IssueResponse response = issueService.addImages(issueId, images);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get farmer's own issues (paginated)")
    public ResponseEntity<PageResponse<IssueResponse>> getMyIssues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageResponse<IssueResponse> response = issueService.getFarmerIssues(
                org.springframework.data.domain.PageRequest.of(page, size));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get issue by ID")
    public ResponseEntity<IssueResponse> getIssue(@PathVariable Long id) {
        IssueResponse response = issueService.getIssueById(id);
        return ResponseEntity.ok(response);
    }
}
