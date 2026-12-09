package com.sti.lostandfound.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

/**
 * Saves uploaded item photos. Only PNG and JPEG files up to 5 MB are accepted.
 * Each photo gets a random file name so names never clash.
 */
@Service
public class FileStorageService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException ex) {
            throw new IllegalStateException("The upload folder could not be created: " + root, ex);
        }
    }

    /**
     * Checks the photo without saving it. Controllers call this before saving the
     * item, so a rejected photo never leaves a half-saved item behind.
     */
    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return;
        }
        String type = file.getContentType();
        if (!"image/png".equals(type) && !"image/jpeg".equals(type)) {
            throw new IllegalArgumentException("The photo must be a PNG or JPEG image.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("The photo must be 5 MB or smaller.");
        }
    }

    /** Saves the file and returns its stored name, or empty when no photo was chosen. */
    public Optional<String> store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Optional.empty();
        }
        validate(file);
        String type = file.getContentType();
        String extension = "image/png".equals(type) ? ".png" : ".jpg";
        String storedName = UUID.randomUUID() + extension;
        try {
            Files.copy(file.getInputStream(), root.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("The photo could not be saved. Please try again.", ex);
        }
        return Optional.of(storedName);
    }
}
