package com.sti.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Form data for submitting a claim on an item. */
public class ClaimForm {

    @NotBlank(message = "Explain why the item belongs to you.")
    @Size(max = 1000, message = "Explanation must be 1000 characters or fewer.")
    private String ownershipExplanation;

    @NotBlank(message = "Give details that prove ownership.")
    @Size(max = 500, message = "Proof details must be 500 characters or fewer.")
    private String verificationDetails;

    @Size(max = 500, message = "Notes must be 500 characters or fewer.")
    private String additionalNotes;

    public String getOwnershipExplanation() { return ownershipExplanation; }
    public void setOwnershipExplanation(String ownershipExplanation) { this.ownershipExplanation = ownershipExplanation; }

    public String getVerificationDetails() { return verificationDetails; }
    public void setVerificationDetails(String verificationDetails) { this.verificationDetails = verificationDetails; }

    public String getAdditionalNotes() { return additionalNotes; }
    public void setAdditionalNotes(String additionalNotes) { this.additionalNotes = additionalNotes; }
}
