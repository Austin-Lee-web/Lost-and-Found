package com.sti.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/**
 * The claim form on the Item Details page: why the item is theirs, and what proof they can show.
 */
public class ClaimForm {

    @NotBlank(message = "Please explain why this item belongs to you.")
    @Size(max = 500, message = "The explanation must be 500 characters or fewer.")
    private String ownershipExplanation;

    @NotBlank(message = "Please describe the proof you can show.")
    @Size(max = 300, message = "The proof details must be 300 characters or fewer.")
    private String proofDetails;

    // The hidden detail the finder recorded. Required only when the item has a secret mark.
    @Size(max = 100, message = "The secret mark must be 100 characters or fewer.")
    private String secretMarkAnswer;

    // Optional photo of the owner with the item. Kept private to the claimant and admins.
    private MultipartFile proofPhoto;

    /** Returns the ownership explanation. */
    public String getOwnershipExplanation() { return ownershipExplanation; }
    /** Sets the ownership explanation. */
    public void setOwnershipExplanation(String ownershipExplanation) { this.ownershipExplanation = ownershipExplanation; }
    /** Returns the proof details. */
    public String getProofDetails() { return proofDetails; }
    /** Sets the proof details. */
    public void setProofDetails(String proofDetails) { this.proofDetails = proofDetails; }
    /** Returns the secret mark answer typed by the claimant. */
    public String getSecretMarkAnswer() { return secretMarkAnswer; }
    /** Sets the secret mark answer. */
    public void setSecretMarkAnswer(String secretMarkAnswer) { this.secretMarkAnswer = secretMarkAnswer; }
    /** Returns the optional proof photo. */
    public MultipartFile getProofPhoto() { return proofPhoto; }
    /** Sets the optional proof photo. */
    public void setProofPhoto(MultipartFile proofPhoto) { this.proofPhoto = proofPhoto; }
}
