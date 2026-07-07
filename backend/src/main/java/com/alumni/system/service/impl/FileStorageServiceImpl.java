package com.alumni.system.service.impl;

import com.alumni.system.service.FileStorageService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final Set<String> ALLOWED_DOCUMENT_EXTENSIONS = Set.of("pdf", "doc", "docx");

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException ex) {
            log.error("Could not initialize upload directory at {}: {}", uploadDir, ex.getMessage());
        }
    }

    @Override
    public String storeFile(MultipartFile file, String subDirectory) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store an empty file.");
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "file");
        String extension = getExtension(originalFilename);

        validateExtension(extension, subDirectory);

        String generatedFilename = UUID.randomUUID() + "." + extension;

        try {
            Path targetDir = Paths.get(uploadDir, subDirectory);
            Files.createDirectories(targetDir);

            Path targetPath = targetDir.resolve(generatedFilename);
            file.transferTo(targetPath.toFile());

            return "/uploads/" + subDirectory + "/" + generatedFilename;
        } catch (IOException ex) {
            log.error("Failed to store file '{}': {}", originalFilename, ex.getMessage());
            throw new RuntimeException("Failed to store file. Please try again.", ex);
        }
    }

    @Override
    public void deleteFile(String relativeUrlPath) {
        if (!StringUtils.hasText(relativeUrlPath)) {
            return;
        }
        try {
            // relativeUrlPath looks like "/uploads/profile-pictures/abc123.jpg"
            String trimmed = relativeUrlPath.replaceFirst("^/uploads/", "");
            Path filePath = Paths.get(uploadDir, trimmed);
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            log.warn("Could not delete file at {}: {}", relativeUrlPath, ex.getMessage());
        }
    }

    private String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1 || lastDot == filename.length() - 1) {
            throw new IllegalArgumentException("Uploaded file must have a valid extension.");
        }
        return filename.substring(lastDot + 1).toLowerCase();
    }

    private void validateExtension(String extension, String subDirectory) {
        boolean isImageContext = subDirectory.contains("picture") || subDirectory.contains("banner");
        boolean isDocumentContext = subDirectory.contains("resume");

        if (isImageContext && !ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Invalid image format. Allowed: " + ALLOWED_IMAGE_EXTENSIONS);
        }
        if (isDocumentContext && !ALLOWED_DOCUMENT_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Invalid document format. Allowed: " + ALLOWED_DOCUMENT_EXTENSIONS);
        }
    }
}
