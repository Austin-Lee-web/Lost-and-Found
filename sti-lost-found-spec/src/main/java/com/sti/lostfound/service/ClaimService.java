package com.sti.lostfound.service;

import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.Student;
import com.sti.lostfound.model.User;

import java.util.List;
import java.util.Optional;

/**
 * OOP: Abstraction - the rules for submitting and reviewing claims.
 * The review order comes from the PendingClaimQueue (first come, first served).
 */
public interface ClaimService {

    /**
     * A student claims a FOUND item. Rules: one active claim per student per item,
     * and the student cannot claim their own report. Result: the new PENDING claim.
     */
    Claim submitClaim(Long itemId, Student claimant, String ownershipExplanation, String proofDetails);

    /**
     * The admin approves a claim. The item becomes CLAIMED, and every other pending
     * claim for the same item is rejected automatically.
     */
    Claim approveClaim(Long claimId, User admin);

    /** The admin rejects a claim and must give a reason. */
    Claim rejectClaim(Long claimId, String reason, User admin);

    /** The admin marks an approved claim COMPLETED after handing over the item. The item becomes RETURNED. */
    Claim completeClaim(Long claimId, User admin);

    /** Returns the next claim in the review line, or empty if none are waiting. */
    Optional<Claim> nextClaimToReview();

    /** Returns one student's claims, newest first. */
    List<Claim> claimsOf(Student claimant);

    /** Returns every claim, for the admin Manage page. */
    List<Claim> findAll();
}
