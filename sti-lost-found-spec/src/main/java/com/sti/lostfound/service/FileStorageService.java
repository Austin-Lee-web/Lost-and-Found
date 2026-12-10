package com.sti.lostfound.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * WHAT THIS FILE DOES:
 * Saves uploaded files. Item photos go to ./data/uploads, which is public because item pages show them.
 * Proof photos go to ./data/private-proofs, which is never served directly. Only the claimant and
 * admins can open them, through ProofPhotoController.
 * Rules: PNG or JPEG only, and 5 MB at most. Each file gets a random name.
 *
 * DITO PUMAPASOK: OOP - encapsulation (the folder paths are private), and abstraction (the controllers
 * call store() and storePrivate() without knowing how files are written). DSA - none in this file.
 */
@Service
public class FileStorageService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;   // 5 MB
    private final Path publicDir = Paths.get("data", "uploads");
    private final Path privateDir = Paths.get("data", "private-proofs");

    /** Saves a public item photo. Returns its new file name, or null when no photo was sent. */
    public String store(MultipartFile file) {
        return saveTo(publicDir, file);
    }

    /** Saves a private proof photo. Returns its new file name, or null when no photo was sent. */
    public String storePrivate(MultipartFile file) {
        return saveTo(privateDir, file);
    }

    /**
     * Returns the path of a private proof photo. The name must look like a UUID with .png or .jpg,
     * so a crafted name cannot reach other folders.
     */
    public Path privateFile(String fileName) {
        if (fileName == null || !fileName.matches("[0-9a-f\\-]+\\.(png|jpg)")) {
            throw new IllegalArgumentException("That file could not be found.");
        }
        Path path = privateDir.resolve(fileName);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("That file could not be found.");
        }
        return path;
    }

    /** Shared save logic: checks the size and type, then copies the file into the folder. */
    private String saveTo(Path folder, MultipartFile file) {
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
            Files.createDirectories(folder);
            String newName = UUID.randomUUID() + extension;   // random name avoids clashes
            Files.copy(file.getInputStream(), folder.resolve(newName));
            return newName;
        } catch (IOException ex) {
            throw new IllegalStateException("The photo could not be saved. Please try again.", ex);
        }
    }
}
