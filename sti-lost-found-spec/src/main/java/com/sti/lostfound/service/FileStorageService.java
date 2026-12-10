package com.sti.lostfound.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Saves uploaded item photos into ./data/uploads.
 * Rules: PNG or JPEG only, and 5 MB at most. Each file gets a random name.
 */
@Service
public class FileStorageService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;   // 5 MB
    private final Path uploadDir = Paths.get("data", "uploads");

    /**
     * Saves the photo and returns its new file name, or null when no photo was sent.
     * Throws IllegalArgumentException with a message the form can show.
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("The photo must be 5 MB or smaller.");
        }
        String extension = switch (String.valueOf(file.getContentType())) {
            case "image/png" -> ".png";
            case "image/jpeg" -> ".jpg";
            default -> throw new IllegalArgumentException("The photo must be a PNG or JPEG image.");
        };
        try {
            Files.createDirectories(uploadDir);
            String newName = UUID.randomUUID() + extension;   // random name avoids clashes
            Files.copy(file.getInputStream(), uploadDir.resolve(newName));
            return newName;
        } catch (IOException ex) {
            throw new IllegalStateException("The photo could not be saved. Please try again.", ex);
        }
    }
}
