package com.sti.lostandfound.service;

import com.sti.lostandfound.model.Claim;
import com.sti.lostandfound.model.ClaimStatus;
import com.sti.lostandfound.model.Student;
import com.sti.lostandfound.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Operations on claims: submitting, reviewing, approving, rejecting, reopening, and completing.
 * ABSTRACTION: controllers depend on this interface, not on the implementation.
 */
public interface ClaimService {

    /** Submits a claim for a FOUND or LOST item. Duplicate active claims are rejected. */
    Claim submitClaim(Long itemId, Student claimant, String ownershipExplanation,
                      String verificationDetails, String additionalNotes);

    Optional<Claim> findById(Long claimId);

    List<Claim> findAll();

    /** Claims matching an optional code/item/name keyword and an optional status. */
    List<Claim> search(String keyword, ClaimStatus status);

    List<Claim> findByClaimant(Student claimant);

    /** The five most recent claims. */
    List<Claim> findRecent();

    /** Next claim waiting for review (first in, first out). Empty if nothing is waiting. */
    Optional<Claim> peekNextPendingClaim();

    /** Approves a PENDING claim, marks the item CLAIMED, and rejects the other pending claims on it. */
    Claim approveClaim(Long claimId, String adminNote, User admin);

    /** Rejects a PENDING claim. */
    Claim rejectClaim(Long claimId, String adminNote, User admin);

    /** Puts a REJECTED claim back into the review queue, if the item is still available. */
    Claim reopenClaim(Long claimId, String adminNote, User admin);

    /** Completes an APPROVED claim and marks the item RETURNED. */
    Claim completeClaim(Long claimId, User admin);

    /**
     * Delete History: permanently deletes the selected claim records. APPROVED claims are refused,
     * because their item is still marked CLAIMED. Returns the number of claims deleted.
     */
    int deleteClaimHistory(List<Long> claimIds, User admin);

    long countByStatus(ClaimStatus status);

    long countActiveForClaimant(Student claimant);

    /** Puts every saved PENDING claim into the review queue. Called once at startup. */
    void reloadQueue();
}