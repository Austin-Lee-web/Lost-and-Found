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
 * WHAT THIS FILE DOES:
 * The MODEL for one CLAIM: a student's request to receive a FOUND item.
 * The admin reviews each claim, then approves or rejects it.
 * Each row in the "claims" table becomes one Claim object.
 *
 * DITO PUMAPASOK: OOP - Encapsulation (private fields, validated setters),
 * Inheritance (claimant is a Student, which is a User), and Abstraction through
 * ClaimStatus rules. DSA - the submittedAt time decides the first-come, first-served
 * order in the PendingClaimQueue.
 */
@Entity
@Table(name = "claims")
public class Claim {

    // Primary key, given by the database automatically.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The item being claimed. Many claims can point to one item (one item, many claimants).
    @ManyToOne(optional = false)
    private Item item;

    // Students and admins who lost an item can claim it, so the type is User (OOP: Inheritance in use).
    @ManyToOne(optional = false)
    private User claimant;

    // The student's reason why the item is theirs.
    @Column(nullable = false, length = 500)
    private String ownershipExplanation;

    // The proof the student says they can show.
    @Column(nullable = false, length = 300)
    private String proofDetails;

    // PENDING, APPROVED, REJECTED, or COMPLETED.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClaimStatus status;

    // The time the student submitted the claim. Used for first-come, first-served order.
    @Column(nullable = false)
    private LocalDateTime submittedAt;

    // The admin's reason. Required when a claim is rejected, and shown to the student.
    @Column(length = 300)
    private String decisionNote;

    // The file name of the claimant's proof photo. Private: only the claimant and admins can open it.
    @Column(length = 255)
    private String proofPhoto;

    // The 6-digit pickup code, created when the claim is approved. Shown only to the claimant.
    @Column(length = 6)
    private String pickupCode;

    // True when the claimant's secret mark did not match. The claim is still sent, but the admin must
    // verify the owner in person before approving. Nullable so existing rows stay valid.
    private Boolean secretMarkMismatch;

    /** No-argument constructor required by JPA. */
    protected Claim() {
    }

    /** Marks the claim when the secret mark did not match. The admin then checks the owner in person. */
    public void flagSecretMarkMismatch() {
        this.secretMarkMismatch = true;
    }

    /** True when the secret mark did not match (shown to the admin as a warning). */
    public boolean isSecretMarkMismatch() {
        return Boolean.TRUE.equals(secretMarkMismatch);
    }

    /**
     * Creates a NEW claim when a student submits the claim form.
     * Rules checked here: the item must be FOUND, and nobody can claim their own report.
     * The claim starts as PENDING, which means "waiting for admin review".
     */
    public Claim(Item item, User claimant, String ownershipExplanation, String proofDetails) {
        if (item == null || claimant == null) {
            throw new IllegalArgumentException("A claim needs an item and a student.");
        }
        // Rule 1: only FOUND items can be claimed.
        if (!item.isClaimable()) {
            throw new IllegalStateException("This item cannot be claimed.");
        }
        // Rule 2: nobody can claim the item they reported.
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

    /** Returns the user who made the claim (a student, or an admin who lost the item). */
    public User getClaimant() {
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
     * Throws IllegalArgumentException if the reason is blank.
     */
    public void reject(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Please give a reason for rejecting this claim.");
        }
        moveTo(ClaimStatus.REJECTED);       // change the status first (it checks the rule)
        this.decisionNote = reason.trim();  // then save the reason
    }

    /**
     * Marks the claim COMPLETED after the item is handed over. Only an APPROVED claim can complete.
     * The admin must type the pickup code that the student received on approval.
     */
    public void complete(String enteredCode) {
        if (pickupCode == null) {
            throw new IllegalStateException("This claim has no pickup code yet. Approve it first.");
        }
        if (enteredCode == null || !pickupCode.equals(enteredCode.trim())) {
            throw new IllegalArgumentException("The pickup code does not match. The item was not marked as handed over.");
        }
        moveTo(ClaimStatus.COMPLETED);
    }

    /**
     * Moves to the next status, but only if ClaimStatus allows it.
     * Throws IllegalStateException when the move is not allowed.
     * Every status change goes through here, so the rules are never skipped.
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

    /** Returns the proof photo file name, or null if none was uploaded. */
    public String getProofPhoto() {
        return proofPhoto;
    }

    /** Saves the proof photo file name. Called once, when the claim is submitted. */
    public void attachProofPhoto(String fileName) {
        this.proofPhoto = fileName;
    }

    /** Returns true if a pickup code has been created for this claim. */
    public boolean hasPickupCode() {
        return pickupCode != null;
    }

    /** Returns the pickup code. Only the claimant and admins may see it. */
    public String getPickupCode() {
        return pickupCode;
    }

    /** Creates the pickup code when the claim is approved. The code must be exactly 6 digits. */
    public void assignPickupCode(String code) {
        if (code == null || !code.matches("\\d{6}")) {
            throw new IllegalArgumentException("A pickup code must be 6 digits.");
        }
        this.pickupCode = code;
    }

    /** Removes the pickup code. ONLY the Undo of an approval uses this. */
    public void clearPickupCode() {
        this.pickupCode = null;
    }
}
