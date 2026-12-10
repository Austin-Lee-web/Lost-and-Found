package com.sti.lostfound.controller;

import com.sti.lostfound.model.Claim;
import com.sti.lostfound.security.CustomUserDetails;
import com.sti.lostfound.service.ClaimService;
import com.sti.lostfound.service.FileStorageService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.nio.file.Path;

/**
 * WHAT THIS FILE DOES:
 * Serves a claim's proof photo, but only to the claimant who sent it and to admins.
 * The proof photos are kept in a private folder, so this route is the only way to open them.
 *
 * DITO PUMAPASOK: OOP - the access rule is in ClaimService (abstraction), and the photo is read
 * through FileStorageService. DSA - none in this file.
 */
@Controller
public class ProofPhotoController {

    private final ClaimService claimService;
    private final FileStorageService fileStorage;

    /** Constructor injection: Spring provides the services. */
    public ProofPhotoController(ClaimService claimService, FileStorageService fileStorage) {
        this.claimService = claimService;
        this.fileStorage = fileStorage;
    }

    /** Returns the proof photo image, or an error if the viewer is not allowed to see it. */
    @GetMapping("/claims/{id}/proof")
    public ResponseEntity<FileSystemResource> proof(@PathVariable Long id,
                                                    @AuthenticationPrincipal CustomUserDetails principal) {
        Claim claim = claimService.viewableClaim(id, principal.getUser());
        if (claim.getProofPhoto() == null) {
            return ResponseEntity.notFound().build();
        }
        Path file = fileStorage.privateFile(claim.getProofPhoto());
        MediaType type = claim.getProofPhoto().endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(type)
                .cacheControl(CacheControl.noStore())   // do not keep a copy in browser caches
                .body(new FileSystemResource(file));
    }
}
