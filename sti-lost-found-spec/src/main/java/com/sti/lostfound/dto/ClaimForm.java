package com.sti.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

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

    /** Returns the ownership explanation. */
    public String getOwnershipExplanation() { return ownershipExplanation; }
    /** Sets the ownership explanation. */
    public void setOwnershipExplanation(String ownershipExplanation) { this.ownershipExplanation = ownershipExplanation; }
    /** Returns the proof details. */
    public String getProofDetails() { return proofDetails; }
    /** Sets the proof details. */
    public void setProofDetails(String proofDetails) { this.proofDetails = proofDetails; }
}
