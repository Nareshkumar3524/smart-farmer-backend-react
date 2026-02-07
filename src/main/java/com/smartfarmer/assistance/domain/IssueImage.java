package com.smartfarmer.assistance.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Stores image path for issue attachments.
 * Images are stored on filesystem (or S3) and path is persisted.
 */
@Entity
@Table(name = "issue_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "image_path", nullable = false, length = 500)
    private String imagePath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issue_id", nullable = false)
    private FarmerIssue issue;
}
