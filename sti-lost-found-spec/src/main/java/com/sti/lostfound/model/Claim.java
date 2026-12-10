package com.sti.lostfound.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * A student's request to receive a FOUND item. The admin reviews it and approves or rejects it.
 * Status changes go through ClaimStatus, the same way Item uses ItemStatus.
 */
@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Item item;

    // Only students make claims, so the type is Student (OOP: Inheritance in use).
    @ManyToOne(optional = false)
    private Student claimant;

    @Column(nullable = false, length = 500)
    private String ownershipExplanation;

    @Column(nullable = false, length = 300)
    private String proofDetails;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClaimStatus status;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    // The admin's reason, required when a claim is rejected.
    @Column(length = 300)
    private String decisionNote;

    /** No-argument constructor required by JPA. */
    protected Claim() {
    }

    /**
     * Creates a claim. Inputs: the item, the student claiming it,
     * why the item belongs to them, and what proof they can show.
     * Rules checked here: the item must be FOUND, and nobody can claim their own report.
     */
    public Claim(Item item, Student claimant, String ownershipExplanation, String proofDetails) {
        if (item == null || claimant == null) {
            throw new IllegalArgumentException("A claim needs an item and a student.");
        }
        if (!item.isClaimable()) {
            throw new IllegalStateException("This item cannot be claimed.");
        }
        if (item.isReportedBy(claimant)) {
            throw new IllegalStateException("You cannot claim an item you reported yourself.");
        }
        this.item = item;
        this.claimant = claimant;
        setOwnershipExplanation(ownershipExplanation);
        setProofDetails(proofDetails);
        this.status = ClaimStatus.PENDING;
        this.submittedAt = LocalDateTime.now();
    }

    /** Returns the database id, or null if the claim has not been saved yet. */
    public Long getId() {
        return id;
    }

    /** Returns the item being claimed. */
    public Item getItem() {
        return item;
    }

    /** Returns the student who made the claim. */
    public Student getClaimant() {
        return claimant;
    }

    /** Returns the claimant's explanation of why the item is theirs. */
    public String getOwnershipExplanation() {
        return ownershipExplanation;
    }

    /** Sets the explanation. Input must not be blank and at most 500 characters. */
    public void setOwnershipExplanation(String ownershipExplanation) {
        if (ownershipExplanation == null || ownershipExplanation.isBlank()) {
            throw new IllegalArgumentException("Please explain why this item belongs to you.");
        }
        if (ownershipExplanation.trim().length() > 500) {
            throw new IllegalArgumentException("The explanation must be 500 characters or fewer.");
        }
        this.ownershipExplanation = ownershipExplanation.trim();
    }

    /** Returns the proof details. */
    public String getProofDetails() {
        return proofDetails;
    }

    /** Sets the proof details. Input must not be blank and at most 300 characters. */
    public void setProofDetails(String proofDetails) {
        if (proofDetails == null || proofDetails.isBlank()) {
            throw new IllegalArgumentException("Please describe the proof you can show.");
        }
        if (proofDetails.trim().length() > 300) {
            throw new IllegalArgumentException("The proof details must be 300 characters or fewer.");
        }
        this.proofDetails = proofDetails.trim();
    }

    /** Returns the current claim status. */
    public ClaimStatus getStatus() {
        return status;
    }

    /** Returns the time the claim was submitted. */
    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    /** Returns the admin's decision note, or null if there is none yet. */
    public String getDecisionNote() {
        return decisionNote;
    }

    /** Approves the claim. Only a PENDING claim can be approved. */
    public void approve() {
        moveTo(ClaimStatus.APPROVED);
    }

    /**
     * Rejects the claim. The admin must give a reason, which the student can read.
     * Input: the reason. Throws IllegalArgumentException if the reason is blank.
     */
    public void reject(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Please give a reason for rejecting this claim.");
        }
        moveTo(ClaimStatus.REJECTED);
        this.decisionNote = reason.trim();
    }

    /** Marks the claim COMPLETED after the item is handed over. Only an APPROVED claim can complete. */
    public void complete() {
        moveTo(ClaimStatus.COMPLETED);
    }

    /**
     * Moves to the next status, but only if ClaimStatus allows it.
     * Input: the target status. Throws IllegalStateException when the move is not allowed.
     */
    private void moveTo(ClaimStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new IllegalStateException("A " + status + " claim cannot be changed to " + next + ".");
        }
        this.status = next;
    }

    /**
     * Puts the claim back to an earlier status and clears the decision note.
     * ONLY the Undo feature uses this. Normal changes must go through approve/reject/complete.
     */
    public void restoreStatus(ClaimStatus previous) {
        this.status = previous;
        this.decisionNote = null;
    }
}
