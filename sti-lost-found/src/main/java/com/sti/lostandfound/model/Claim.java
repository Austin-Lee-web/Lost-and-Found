package com.sti.lostandfound.model;

import com.sti.lostandfound.exception.InvalidStatusTransitionException;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A student's request to receive an item they say belongs to them.
 * ENCAPSULATION: status changes happen only through approve(), reject(), reopen(), and markCompleted().
 */
@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique, human-readable ID such as CLM-9F8E7D6C. */
    @Column(nullable = false, unique = true, length = 20)
    private String claimCode;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "claimant_id", nullable = false)
    private Student claimant;

    @Column(nullable = false, length = 1000)
    private String ownershipExplanation;

    @Column(nullable = false, length = 500)
    private String verificationDetails;

    @Column(length = 500)
    private String additionalNotes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClaimStatus status = ClaimStatus.PENDING;

    @Column(length = 500)
    private String adminDecisionNote;

    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    private LocalDateTime decidedAt;

    /** Required by JPA. */
    protected Claim() {
    }

    /**
     * Creates a new claim with status PENDING.
     * Duplicate-claim checks are handled by ClaimService before this constructor runs.
     */
    public Claim(Item item, Student claimant, String ownershipExplanation,
                 String verificationDetails, String additionalNotes) {
        if (item == null) {
            throw new IllegalArgumentException("Item is required.");
        }
        if (claimant == null) {
            throw new IllegalArgumentException("Claimant is required.");
        }
        if (!item.isClaimable()) {
            throw new IllegalStateException("This item is no longer available for claiming.");
        }
        this.claimCode = "CLM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.item = item;
        this.claimant = claimant;
        this.ownershipExplanation = FieldValidator.requireText(
                ownershipExplanation, "Ownership explanation", 1000);
        this.verificationDetails = FieldValidator.requireText(
                verificationDetails, "Verification details", 500);
        this.additionalNotes = FieldValidator.optionalText(
                additionalNotes, "Additional notes", 500);
    }

    // ---------- Getters ----------

    public Long getId() {
        return id;
    }

    public String getClaimCode() {
        return claimCode;
    }

    public Item getItem() {
        return item;
    }

    public Student getClaimant() {
        return claimant;
    }

    public String getOwnershipExplanation() {
        return ownershipExplanation;
    }

    public String getVerificationDetails() {
        return verificationDetails;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public String getAdminDecisionNote() {
        return adminDecisionNote;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }

    // ---------- Status transitions ----------

    /** Approves a PENDING claim. */
    public void approve(String adminNote) {
        transitionTo(ClaimStatus.APPROVED, adminNote);
    }

    /** Rejects a PENDING claim. */
    public void reject(String adminNote) {
        transitionTo(ClaimStatus.REJECTED, adminNote);
    }

    /** Marks an APPROVED claim as completed after the item is handed back. */
    public void markCompleted() {
        transitionTo(ClaimStatus.COMPLETED, null);
    }

    /** Reopens a REJECTED claim so it can be reviewed again. */
    public void reopen(String adminNote) {
        transitionTo(ClaimStatus.PENDING, adminNote);
        this.decidedAt = null;   // no decision yet again
    }

    private void transitionTo(ClaimStatus next, String adminNote) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidStatusTransitionException(
                    "A claim cannot move from " + status + " to " + next + ".");
        }
        this.status = next;
        this.decidedAt = LocalDateTime.now();
        if (adminNote != null && !adminNote.isBlank()) {
            this.adminDecisionNote = FieldValidator.requireText(adminNote, "Admin note", 500);
        }
    }
}