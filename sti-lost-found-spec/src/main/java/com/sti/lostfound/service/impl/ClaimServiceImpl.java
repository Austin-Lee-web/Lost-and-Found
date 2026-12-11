package com.sti.lostfound.service.impl;

import com.sti.lostfound.datastructure.DataStructureManager;
import com.sti.lostfound.model.ActivityType;
import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.ClaimStatus;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.Role;
import com.sti.lostfound.model.User;
import com.sti.lostfound.repository.ClaimRepository;
import com.sti.lostfound.repository.ItemRepository;
import com.sti.lostfound.service.ActivityLogService;
import com.sti.lostfound.service.ClaimService;
import com.sti.lostfound.service.ItemDeletionService;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

/**
 * WHAT THIS FILE DOES:
 * Implements the claim rules from ClaimService: submit a claim, approve it (which rejects the rival
 * claims), reject it with a reason, and complete it (the item becomes RETURNED). Every decision is
 * also written to the Queue, the Stack (for Undo), and the activity log.
 *
 * DITO PUMAPASOK: OOP - abstraction (this class implements the ClaimService interface), encapsulation
 * (status changes go through methods such as claim.approve() and item.changeStatus(), which check the
 * allowed transitions), and polymorphism through the User type. DSA - the Queue (enqueueClaim,
 * removeClaim, nextClaimToReview), the Stack (recordAction with an undo Runnable), and a stream
 * filter over an ArrayList of claims to find the rival claims.
 */

/**
 * OOP: Abstraction in use - implements the ClaimService contract.
 * Applies the claim rules: one claim per student per item, approval rejects rival claims,
 * and every decision is recorded on the Stack (for Undo) and in the audit log.
 */
@Service
public class ClaimServiceImpl implements ClaimService {

    // A student may not claim the same item again while a claim is pending, approved, or completed.
    private static final List<ClaimStatus> BLOCKING_STATUSES =
            List.of(ClaimStatus.PENDING, ClaimStatus.APPROVED, ClaimStatus.COMPLETED);

    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private final DataStructureManager data;
    private final ActivityLogService activityLog;
    private final PasswordEncoder passwordEncoder;          // checks the secret marks
    private final SecureRandom random = new SecureRandom(); // makes the pickup codes
    private final ItemDeletionService deletion;             // auto-deletes closed lost reports

    /** Constructor injection: Spring provides every dependency. */
    public ClaimServiceImpl(ClaimRepository claimRepository, ItemRepository itemRepository,
                            DataStructureManager data, ActivityLogService activityLog,
                            PasswordEncoder passwordEncoder, ItemDeletionService deletion) {
        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
        this.data = data;
        this.activityLog = activityLog;
        this.passwordEncoder = passwordEncoder;
        this.deletion = deletion;
    }

    /**
     * Submits a claim. The Claim constructor checks that the item is FOUND and that the student
     * did not report it. This method checks for a duplicate claim, then joins the review queue.
     */
    @Override
    @Transactional
    public Claim submitClaim(Long itemId, User claimant, String ownershipExplanation, String proofDetails,
                             String secretMarkAnswer, String proofPhoto) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("That item could not be found."));
        if (claimRepository.existsByItemAndClaimantAndStatusIn(item, claimant, BLOCKING_STATUSES)) {
            throw new IllegalStateException("You have already claimed this item.");
        }
        // Server-side check (the page hides the button too): a found report linked to a lost
        // report can only be claimed by the student who lost the item.
        if (item.getMatchedLost() != null && !item.getMatchedLost().isReportedBy(claimant)) {
            throw new IllegalStateException("This found item belongs to a lost report. Only the owner of that lost report can claim it.");
        }
        // Secret mark: a wrong answer does not block the claim. It is flagged, and the admin must
        // verify the owner in person (school ID and proof) before approving.
        // The answer is compared with passwordEncoder.matches(), because only the hash is stored.
        boolean markMismatch = item.hasSecretMark()
                && (secretMarkAnswer == null || !passwordEncoder.matches(secretMarkAnswer.trim(), item.getSecretMarkHash()));
        Claim claim = new Claim(item, claimant, ownershipExplanation, proofDetails);
        claim.attachProofPhoto(proofPhoto);      // private proof photo, may be null
        if (markMismatch) {
            claim.flagSecretMarkMismatch();
        }
        Claim saved = claimRepository.save(claim);
        data.enqueueClaim(saved);                 // DSA: Queue - added to the back of the line
        activityLog.log(ActivityType.CLAIM_SUBMITTED,
                "Claim #" + saved.getId() + " submitted for " + item.getTicketNumber()
                        + (markMismatch ? " (secret mark did not match)" : ""), claimant);
        return saved;
    }

    /**
     * Approves a claim, then:
     * 1) the item becomes CLAIMED,
     * 2) every other PENDING claim for the same item is rejected,
     * 3) the action is pushed on the Stack so it can be undone.
     */
    @Override
    @Transactional
    public Claim approveClaim(Long claimId, User admin) {
        requireAdmin(admin);
        Claim claim = getClaimOrThrow(claimId);
        requireNotClaimant(claim, admin);
        Item item = claim.getItem();
        ItemStatus previousItemStatus = item.getStatus();

        claim.assignPickupCode(newPickupCode());   // the student sees this 6-digit code
        claim.approve();                          // PENDING -> APPROVED, checked by ClaimStatus
        item.changeStatus(ItemStatus.CLAIMED);    // FOUND -> CLAIMED, checked by ItemStatus

        // Find the rival claims: other PENDING claims on the same item.
        // This is a stream filter over a List (linear search, like ArrayList in DSA).
        List<Claim> rivals = claimRepository.findByItem(item).stream()
                .filter(other -> !other.getId().equals(claim.getId()))
                .filter(other -> other.getStatus() == ClaimStatus.PENDING)
                .toList();
        for (Claim rival : rivals) {
            rival.reject("Another claim for this item was approved.");
            data.removeClaim(rival);              // DSA: remove them from the queue too
        }

        claimRepository.save(claim);
        claimRepository.saveAll(rivals);
        itemRepository.save(item);
        data.removeClaim(claim);
        data.updateItem(item);

        activityLog.log(ActivityType.CLAIM_APPROVED,
                "Approved claim #" + claim.getId() + " for " + item.getTicketNumber(), admin);
        data.recordAction("Approved claim #" + claim.getId() + " for " + item.getTicketNumber(),
                () -> undoApproval(claim, item, previousItemStatus, rivals));   // DSA: Stack push
        return claim;
    }

    /** Rejects a claim with a required reason, removes it from the queue, and records it for Undo. */
    @Override
    @Transactional
    public Claim rejectClaim(Long claimId, String reason, User admin) {
        requireAdmin(admin);
        Claim claim = getClaimOrThrow(claimId);
        requireNotClaimant(claim, admin);
        claim.reject(reason);                     // the reason is required and checked by Claim
        Claim saved = claimRepository.save(claim);
        data.removeClaim(saved);
        activityLog.log(ActivityType.CLAIM_REJECTED,
                "Rejected claim #" + saved.getId() + ": " + saved.getDecisionNote(), admin);
        data.recordAction("Rejected claim #" + saved.getId(), () -> undoRejection(saved));   // DSA: Stack push
        return saved;
    }

    /** Marks an approved claim COMPLETED and the item RETURNED after the handover. */
    @Override
    @Transactional
    public Claim completeClaim(Long claimId, String pickupCode, User admin) {
        requireAdmin(admin);
        Claim claim = getClaimOrThrow(claimId);
        requireNotClaimant(claim, admin);
        claim.complete(pickupCode);               // APPROVED -> COMPLETED, and the pickup code must match
        Item item = claim.getItem();
        item.changeStatus(ItemStatus.RETURNED);   // CLAIMED -> RETURNED
        claimRepository.save(claim);
        itemRepository.save(item);
        data.updateItem(item);
        activityLog.log(ActivityType.CLAIM_COMPLETED,
                "Completed claim #" + claim.getId() + "; " + item.getTicketNumber() + " returned", admin);
        // Auto-delete: the lost report was claimed and handed over, so its records are removed.
        if (item.getMatchedLost() != null) {
            deletion.delete(item.getMatchedLost(), admin, "item was claimed and handed over");
        }
        return claim;
    }

    /** Returns the claim at the front of the queue (first come, first served). */
    @Override
    public Optional<Claim> nextClaimToReview() {
        return data.nextClaimToReview();
    }

    /** Returns one student's claims, newest first. */
    @Override
    @Transactional(readOnly = true)
    public List<Claim> claimsOf(User claimant) {
        return claimRepository.findByClaimantOrderBySubmittedAtDesc(claimant);
    }

    /** Returns every claim, newest first, for the admin Manage page. */
    @Override
    @Transactional(readOnly = true)
    public List<Claim> findAll() {
        return claimRepository.findAll(Sort.by(Sort.Direction.DESC, "submittedAt"));
    }

    /**
     * Reverses an approval: the claim goes back to PENDING, the item goes back to FOUND,
     * and the rival claims are restored and put back in the queue.
     * Used only by Undo, through the Stack.
     * Note: enqueueClaim() adds them to the BACK of the queue, so their original order is not kept.
     */
    private void undoApproval(Claim claim, Item item, ItemStatus previousItemStatus, List<Claim> rivals) {
        claim.restoreStatus(ClaimStatus.PENDING);
        claim.clearPickupCode();                  // the code only belongs to an approved claim
        claimRepository.save(claim);
        data.enqueueClaim(claim);
        for (Claim rival : rivals) {
            rival.restoreStatus(ClaimStatus.PENDING);
            claimRepository.save(rival);
            data.enqueueClaim(rival);
        }
        item.restoreStatus(previousItemStatus);
        itemRepository.save(item);
        data.updateItem(item);
    }

    /** Reverses a rejection: the claim goes back to PENDING and into the queue. Used only by Undo. */
    private void undoRejection(Claim claim) {
        claim.restoreStatus(ClaimStatus.PENDING);
        claimRepository.save(claim);
        data.enqueueClaim(claim);
    }

    /** Creates a random 6-digit pickup code. SecureRandom makes it hard to guess. */
    private String newPickupCode() {
        return String.format("%06d", random.nextInt(1_000_000));
    }

    /** Returns the claim only if the viewer is its claimant or an admin. */
    @Override
    @Transactional(readOnly = true)
    public Claim viewableClaim(Long claimId, User viewer) {
        Claim claim = getClaimOrThrow(claimId);
        boolean isClaimant = viewer != null && claim.getClaimant().getId() != null
                && claim.getClaimant().getId().equals(viewer.getId());
        boolean isAdmin = viewer != null && viewer.getRole() == Role.ADMIN;
        if (!isClaimant && !isAdmin) {
            throw new IllegalStateException("You cannot open this file.");
        }
        return claim;
    }

    /** Loads a claim by id, or throws a clear message if it does not exist. */
    private Claim getClaimOrThrow(Long claimId) {
        return claimRepository.findById(claimId)
                .orElseThrow(() -> new IllegalArgumentException("That claim could not be found."));
    }

    /**
     * Conflict of interest: an admin who lost an item cannot review their own claim on it.
     * Another admin must approve, reject, or hand over the item.
     */
    private void requireNotClaimant(Claim claim, User admin) {
        if (claim.getClaimant().getId().equals(admin.getId())) {
            throw new IllegalStateException("You cannot review your own claim. Another admin must handle it.");
        }
    }

    /** Only administrators can review claims. Throws IllegalStateException for anyone else. */
    private void requireAdmin(User user) {
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new IllegalStateException("Only administrators can review claims.");
        }
    }

    /** Returns every claim made on one item, read from the database. */
    @Override
    @Transactional(readOnly = true)
    public List<Claim> claimsOnItem(Item item) {
        return claimRepository.findByItem(item);
    }
}
