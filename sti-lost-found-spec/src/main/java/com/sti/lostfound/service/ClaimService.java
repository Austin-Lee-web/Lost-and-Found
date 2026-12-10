package com.sti.lostfound.service;

import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.Student;
import com.sti.lostfound.model.User;

import java.util.List;
import java.util.Optional;

/**
 * WHAT THIS FILE DOES:
 * The CONTRACT (list of rules) for claims: submit, approve, reject, complete, and list.
 * It only lists the methods. ClaimServiceImpl does the actual work.
 *
 * DITO PUMAPASOK: OOP - Abstraction (controllers depend on this interface, not on the
 * implementation). DSA - nextClaimToReview() reads from the PendingClaimQueue (a Queue,
 * first come, first served).
 */
public interface ClaimService {

    /**
     * A student claims a FOUND item. Rules: one active claim per student per item,
     * and the student cannot claim their own report. Returns the new PENDING claim.
     */
    Claim submitClaim(Long itemId, Student claimant, String ownershipExplanation, String proofDetails,
                      String secretMarkAnswer, String proofPhoto);

    /**
     * The admin approves a claim. The item becomes CLAIMED, and every other pending
     * claim for the same item is rejected automatically (only one person can get it).
     */
    Claim approveClaim(Long claimId, User admin);

    /** The admin rejects a claim and must give a reason. */
    Claim rejectClaim(Long claimId, String reason, User admin);

    /** The admin marks an approved claim COMPLETED after handing over the item. The item becomes RETURNED. */
    Claim completeClaim(Long claimId, String pickupCode, User admin);

    /**
     * Returns a claim only if the viewer may see its private files: the claimant or an admin.
     * Throws IllegalStateException for anyone else.
     */
    Claim viewableClaim(Long claimId, User viewer);

    /** Returns the next claim in the review line (the front of the Queue), or empty if none are waiting. */
    Optional<Claim> nextClaimToReview();

    /** Returns one student's claims, newest first, for the My Activity page. */
    List<Claim> claimsOf(Student claimant);

    /** Returns every claim, for the admin Manage page. */
    List<Claim> findAll();

    /** Returns every claim made on one item (used on the LOST report page). */
    List<Claim> claimsOnItem(Item item);
}
