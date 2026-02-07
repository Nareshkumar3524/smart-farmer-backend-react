package com.smartfarmer.assistance.service;

import com.smartfarmer.assistance.domain.*;
import com.smartfarmer.assistance.dto.*;
import com.smartfarmer.assistance.exception.BadRequestException;
import com.smartfarmer.assistance.exception.ResourceNotFoundException;
import com.smartfarmer.assistance.repository.FarmerIssueRepository;
import com.smartfarmer.assistance.repository.IssueImageRepository;
import com.smartfarmer.assistance.repository.ExpertResponseRepository;
import com.smartfarmer.assistance.security.CustomUserDetails;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IssueService {

    private final FarmerIssueRepository issueRepository;
    private final IssueImageRepository imageRepository;
    private final ExpertResponseRepository responseRepository;
    private final AuthService authService;
    private final FileStorageService fileStorageService;

    @Transactional
    public IssueResponse createIssue(CreateIssueRequest request, List<MultipartFile> images) {
        User farmer = authService.getCurrentUser();

        if (farmer.getRole() != User.UserRole.FARMER) {
            throw new BadRequestException("Only farmers can create issues");
        }

        FarmerIssue issue = FarmerIssue.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .status(FarmerIssue.IssueStatus.OPEN)
                .farmer(farmer)
                .build();

        issue = issueRepository.save(issue);
        log.info("Created issue {} by farmer {}", issue.getId(), farmer.getId());

        if (images != null && !images.isEmpty()) {
            int maxFiles = fileStorageService.getMaxFilesPerIssue();
            if (images.size() > maxFiles) {
                throw new BadRequestException("Maximum " + maxFiles + " images allowed per issue");
            }
            for (MultipartFile image : images) {
                if (!image.isEmpty()) {
                    String path = fileStorageService.storeImage(issue.getId(), image);
                    IssueImage issueImage = IssueImage.builder()
                            .imagePath(path)
                            .issue(issue)
                            .build();
                    issue.getImages().add(imageRepository.save(issueImage));
                }
            }
        }

        return mapToResponse(issue);
    }

    @Transactional
    public IssueResponse addImages(Long issueId, List<MultipartFile> images) {
        FarmerIssue issue = getIssueAndValidateOwnership(issueId);

        int currentCount = issue.getImages().size();
        int maxFiles = fileStorageService.getMaxFilesPerIssue();
        if (currentCount + images.size() > maxFiles) {
            throw new BadRequestException("Maximum " + maxFiles + " images allowed. Current: " + currentCount);
        }

        for (MultipartFile image : images) {
            if (!image.isEmpty()) {
                String path = fileStorageService.storeImage(issueId, image);
                IssueImage issueImage = IssueImage.builder()
                        .imagePath(path)
                        .issue(issue)
                        .build();
                imageRepository.save(issueImage);
                issue.getImages().add(issueImage);
            }
        }

        return mapToResponse(issueRepository.findById(issueId).orElse(issue));
    }

    public IssueResponse getIssueById(Long id) {
        FarmerIssue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", id));

        User currentUser = authService.getCurrentUser();
        if (currentUser.getRole() == User.UserRole.FARMER && !issue.getFarmer().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Issue not found");
        }

        return mapToResponse(issue);
    }

    public PageResponse<IssueResponse> getFarmerIssues(Pageable pageable) {
        User farmer = authService.getCurrentUser();
        Page<FarmerIssue> page = issueRepository.findByFarmerId(farmer.getId(), pageable);
        return buildPageResponse(page);
    }

    public PageResponse<IssueResponse> getAllIssues(
            FarmerIssue.IssueCategory category,
            FarmerIssue.IssueStatus status,
            Pageable pageable) {

        if (!isAdminOrExpert()) {
            throw new BadRequestException("Access denied");
        }

        Specification<FarmerIssue> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<FarmerIssue> page = issueRepository.findAll(spec, pageable);
        return buildPageResponse(page);
    }

    @Transactional
    public IssueResponse addExpertResponse(Long issueId, ExpertResponseRequest request) {
        FarmerIssue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));

        if (!isAdminOrExpert()) {
            throw new BadRequestException("Only admin/expert can add responses");
        }

        User expert = authService.getCurrentUser();

        ExpertResponse response = ExpertResponse.builder()
                .solutionText(request.getSolutionText())
                .issue(issue)
                .expert(expert)
                .build();

        responseRepository.save(response);
        issue.getResponses().add(response);

        if (issue.getStatus() == FarmerIssue.IssueStatus.OPEN) {
            issue.setStatus(FarmerIssue.IssueStatus.IN_PROGRESS);
            issueRepository.save(issue);
        }

        log.info("Expert {} responded to issue {}", expert.getId(), issueId);
        return mapToResponse(issueRepository.findById(issueId).orElse(issue));
    }

    @Transactional
    public IssueResponse updateIssueStatus(Long issueId, UpdateIssueStatusRequest request) {
        FarmerIssue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));

        if (!isAdminOrExpert()) {
            throw new BadRequestException("Only admin/expert can update status");
        }

        issue.setStatus(request.getStatus());
        issueRepository.save(issue);
        log.info("Updated issue {} status to {}", issueId, request.getStatus());

        return mapToResponse(issue);
    }

    private FarmerIssue getIssueAndValidateOwnership(Long issueId) {
        FarmerIssue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));

        User currentUser = authService.getCurrentUser();
        if (currentUser.getRole() != User.UserRole.FARMER || !issue.getFarmer().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only add images to your own issues");
        }
        return issue;
    }

    private boolean isAdminOrExpert() {
        User user = authService.getCurrentUser();
        return user.getRole() == User.UserRole.ADMIN || user.getRole() == User.UserRole.EXPERT;
    }

    private IssueResponse mapToResponse(FarmerIssue issue) {
        List<String> imagePaths = issue.getImages().stream()
                .map(IssueImage::getImagePath)
                .collect(Collectors.toList());

        List<ExpertResponseDto> responseDtos = issue.getResponses().stream()
                .map(r -> ExpertResponseDto.builder()
                        .id(r.getId())
                        .solutionText(r.getSolutionText())
                        .expertId(r.getExpert().getId())
                        .expertName(r.getExpert().getName())
                        .respondedAt(r.getRespondedAt())
                        .build())
                .collect(Collectors.toList());

        return IssueResponse.builder()
                .id(issue.getId())
                .title(issue.getTitle())
                .description(issue.getDescription())
                .category(issue.getCategory())
                .status(issue.getStatus())
                .farmerId(issue.getFarmer().getId())
                .farmerName(issue.getFarmer().getName())
                .createdAt(issue.getCreatedAt())
                .imagePaths(imagePaths)
                .responses(responseDtos)
                .build();
    }

    private PageResponse<IssueResponse> buildPageResponse(Page<FarmerIssue> page) {
        List<IssueResponse> content = page.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.<IssueResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
