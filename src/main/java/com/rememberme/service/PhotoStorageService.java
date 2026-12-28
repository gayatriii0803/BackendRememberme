package com.rememberme.service;

import com.rememberme.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * Validates and saves uploaded memory photos under `<uploadDir>/memories/`.
 * Uses random UUID filenames to prevent path traversal and overwriting.
 */
@Service
public class PhotoStorageService {

    private static final long MAX_BYTES = 5 * 1024 * 1024; // 5 MB
    private static final Map<String, String> ALLOWED_CONTENT_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/jpg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    private final Path memoriesDir;

    public PhotoStorageService(@Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.memoriesDir = Paths.get(uploadDir).toAbsolutePath().normalize().resolve("memories");
    }

    public String saveMemoryPhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please select an image file.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Image must be 5 MB or smaller.");
        }

        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        String extension = ALLOWED_CONTENT_TYPES.get(contentType);
        if (extension == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only JPEG, PNG, and WebP images are allowed.");
        }

        try {
            Files.createDirectories(memoriesDir);
            String filename = UUID.randomUUID() + extension;
            Path target = memoriesDir.resolve(filename).normalize();
            if (!target.startsWith(memoriesDir)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file path.");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/memories/" + filename;
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the image file.");
        }
    }

    public void deleteIfExists(String photoUrl) {
        if (photoUrl == null || !photoUrl.startsWith("/uploads/memories/")) {
            return;
        }
        String filename = photoUrl.substring("/uploads/memories/".length());
        if (filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            return;
        }
        try {
            Files.deleteIfExists(memoriesDir.resolve(filename).normalize());
        } catch (IOException ignored) {
            // Best-effort cleanup
        }
    }
}
