package com.smartfarmer.assistance.service;

import com.smartfarmer.assistance.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Handles file storage on local filesystem.
 * Structure: uploadDir/issues/{issueId}/{uuid}-{originalFilename}
 */
@Slf4j
@Service
public class FileStorageService {

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");

    @Value("${app.upload.dir:${user.home}/smart-farmer-uploads}")
    private String uploadDir;

    @Value("${app.upload.max-files-per-issue:5}")
    private int maxFilesPerIssue;

    public String storeImage(Long issueId, MultipartFile file) {
        validateFile(file);

        try {
            Path issueDir = Paths.get(uploadDir, "issues", String.valueOf(issueId));
            Files.createDirectories(issueDir);

            String originalFilename = file.getOriginalFilename();
            String extension = getExtension(originalFilename);
            String newFilename = UUID.randomUUID() + "." + extension;

            Path targetPath = issueDir.resolve(newFilename);
            Files.copy(file.getInputStream(), targetPath);

            String relativePath = "issues/" + issueId + "/" + newFilename;
            log.info("Stored image: {}", relativePath);
            return relativePath;
        } catch (IOException e) {
            log.error("Failed to store file", e);
            throw new BadRequestException("Failed to store file: " + e.getMessage());
        }
    }

    public Path getFilePath(String relativePath) {
        return Paths.get(uploadDir).resolve(relativePath);
    }

    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String extension = getExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BadRequestException("Invalid file type. Allowed: jpg, jpeg, png, gif, webp");
        }
    }

    public int getMaxFilesPerIssue() {
        return maxFilesPerIssue;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return null;
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}
