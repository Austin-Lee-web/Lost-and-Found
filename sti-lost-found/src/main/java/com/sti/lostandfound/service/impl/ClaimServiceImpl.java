package com.sti.lostandfound.service.impl;

import com.sti.lostandfound.datastructure.DataStructureManager;
import com.sti.lostandfound.exception.DuplicateClaimException;
import com.sti.lostandfound.exception.ResourceNotFoundException;
import com.sti.lostandfound.model.ActivityType;
import com.sti.lostandfound.model.Claim;
import com.sti.lostandfound.model.ClaimStatus;
import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.ItemStatus;
import com.sti.lostandfound.model.Student;
import com.sti.lostandfound.model.User;
import com.sti.lostandfound.repository.ClaimRepository;
import com.sti.lostandfound.service.ActivityLogService;
import com.sti.lostandfound.service.ClaimService;
import com.sti.lostandfound.service.ItemService;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of ClaimService. Holds the claim processing rules.
 */
@Service
public class ClaimServiceImpl implements ClaimService {

    /** Statuses that count as "still in progress" for a student's duplicate check. */
    private static final List<ClaimStatus> ACTIVE_STATUSES =
            List.of(ClaimStatus.PENDING, ClaimStatus.APPROVED);

    /** Statuses that mean an item has already been successfully claimed. */
    private static final List<ClaimStatus> SUCCESSFUL_STATUSES =
            List.of(ClaimStatus.APPROVED, ClaimStatus.COMPLETED);

    private final ClaimRepository claimRepository;
    private final ItemService itemService;
    private final ActivityLogService activityLogService;
    private final DataStructureManager dataStructures;

    public ClaimServiceImpl(ClaimRepository claimRepository, ItemService itemService,
                            ActivityLogService activityLogService, DataStructureManager dataStructures) {
        this.claimRepository = claimRepository;
        this.itemService = itemService;
        this.activityLogService = activityLogService;
        this.dataStructures = dataStructures;
    }

    @Override
    @Transactional
    public Claim submitClaim(Long itemId, Student claimant, String ownershipExplanation,
                             String verificationDetails, String additionalNotes) {
        Item item = itemService.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("The item you selected does not exist."));

        if (!item.isClaimable()) {
            throw new IllegalStateException("This item is no longer available for claiming.");
        }
        if (item.getReporter().getId().equals(claimant.getId())) {
            throw new IllegalStateException("You cannot claim an item you reported yourself.");
        }
        if (claimRepository.existsByItemAndClaimantAndStatusIn(item, claimant, ACTIVE_STATUSES)) {
            throw new DuplicateClaimException("You already have an active claim for this item.");
        }

        // The Claim constructor validates the text fields.
        Claim claim = new Claim(item, claimant, ownershipExplanation, verificationDetails, additionalNotes);
        Claim saved = claimRepository.save(claim);
        dataStructures.enqueueClaim(saved);   // Queue: join the back of the review line
        activityLogService.log(ActivityType.CLAIM_SUBMITTED,
                "Submitted claim " + saved.getClaimCode() + " for item " + item.getItemCode(), claimant);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Claim> findById(Long claimId) {
        return claimRepository.findById(claimId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Claim> findAll() {
        return claimRepository.findAll(Sort.by(Sort.Direction.DESC, "submittedAt"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Claim> search(String keyword, ClaimStatus status) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return claimRepository.findAll(Sort.by(Sort.Direction.DESC, "submittedAt")).stream()
                .filter(claim -> status == null || claim.getStatus() == status)
                .filter(claim -> needle.isEmpty()
                        || claim.getClaimCode().toLowerCase(Locale.ROOT).contains(needle)
                        || claim.getItem().getItemCode().toLowerCase(Locale.ROOT).contains(needle)
                        || claim.getClaimant().getFullName().toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Claim> findByClaimant(Student claimant) {
        return claimRepository.findByClaimantOrderBySubmittedAtDesc(claimant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Claim> findRecent() {
        return claimRepository.findTop5ByOrderBySubmittedAtDesc();
    }

    /**
     * Looks at the front of the queue. Claims that were already decided are removed from the queue
     * as they are found, so the admin always sees the next claim that still needs a decision.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Claim> peekNextPendingClaim() {
        while (true) {
            Optional<Claim> front = dataStructures.peekClaim();
            if (front.isEmpty()) {
                return Optional.empty();
            }
            Optional<Claim> fresh = claimRepository.findById(front.get().getId());
            if (fresh.isPresent() && fresh.get().getStatus() == ClaimStatus.PENDING) {
                return fresh;
            }
            dataStructures.dequeueClaim();   // Already decided or deleted: drop the stale entry.
        }
    }

    @Override
    @Transactional
    public Claim approveClaim(Long claimId, String adminNote, User admin) {
        Claim claim = getOrThrow(claimId);
        Item item = claim.getItem();

        // Only one claim may ever succeed for an item.
        if (claimRepository.existsByItemAndStatusIn(item, SUCCESSFUL_STATUSES)) {
            throw new IllegalStateException("Another claim has already been approved for this item.");
        }

        claim.approve(adminNote);                                   // PENDING -> APPROVED
        itemService.changeStatus(item.getId(), ItemStatus.CLAIMED, admin);

        // The other pending claims on this item can no longer succeed, so they are rejected.
        for (Claim other : claimRepository.findByItem(item)) {
            if (other.getStatus() == ClaimStatus.PENDING && !other.getId().equals(claimId)) {
                other.reject("Another claim for this item was approved.");
                activityLogService.log(ActivityType.CLAIM_REJECTED,
                        "Rejected claim " + other.getClaimCode() + " automatically", admin);
            }
        }

        activityLogService.log(ActivityType.CLAIM_APPROVED,
                "Approved claim " + claim.getClaimCode() + " for item " + item.getItemCode(), admin);
        return claim;
    }

    @Override
    @Transactional
    public Claim rejectClaim(Long claimId, String adminNote, User admin) {
        Claim claim = getOrThrow(claimId);
        claim.reject(adminNote);                                    // PENDING -> REJECTED
        activityLogService.log(ActivityType.CLAIM_REJECTED,
                "Rejected claim " + claim.getClaimCode(), admin);
        return claim;
    }

    @Override
    @Transactional
    public Claim reopenClaim(Long claimId, String adminNote, User admin) {
        Claim claim = getOrThrow(claimId);
        Item item = claim.getItem();

        if (!item.isClaimable()) {
            throw new IllegalStateException("This item is no longer available, so the claim cannot be reopened.");
        }
        if (claimRepository.existsByItemAndClaimantAndStatusIn(item, claim.getClaimant(), ACTIVE_STATUSES)) {
            throw new IllegalStateException("This student already has an active claim for this item.");
        }

        claim.reopen(adminNote);                                        // REJECTED -> PENDING
        dataStructures.removeClaimsFromQueue(List.of(claim.getId()));   // avoid a duplicate queue entry
        dataStructures.enqueueClaim(claim);                             // back of the review line
        activityLogService.log(ActivityType.CLAIM_SUBMITTED,
                "Reopened claim " + claim.getClaimCode() + " for item " + item.getItemCode(), admin);
        return claim;
    }

    @Override
    @Transactional
    public Claim completeClaim(Long claimId, User admin) {
        Claim claim = getOrThrow(claimId);
        claim.markCompleted();                                      // APPROVED -> COMPLETED
        itemService.changeStatus(claim.getItem().getId(), ItemStatus.RETURNED, admin);
        activityLogService.log(ActivityType.CLAIM_COMPLETED,
                "Completed claim " + claim.getClaimCode() + "; item returned", admin);
        return claim;
    }

    @Override
    @Transactional
    public int deleteClaimHistory(List<Long> claimIds, User admin) {
        if (claimIds == null || claimIds.isEmpty()) {
            throw new IllegalArgumentException("Select at least one record to delete.");
        }
        List<Long> ids = new ArrayList<>(new LinkedHashSet<>(claimIds));
        List<Claim> claims = claimRepository.findAllById(ids);
        if (claims.size() != ids.size()) {
            throw new IllegalArgumentException(
                    "Some selected claim records no longer exist. Refresh the page and try again.");
        }

        // An APPROVED claim keeps its item marked CLAIMED. Deleting it would leave the item stuck,
        // so the whole request is refused and nothing is deleted.
        List<String> approved = claims.stream()
                .filter(claim -> claim.getStatus() == ClaimStatus.APPROVED)
                .map(Claim::getClaimCode)
                .toList();
        if (!approved.isEmpty()) {
            throw new IllegalStateException("Approved claims cannot be deleted: " + String.join(", ", approved)
                    + ". Complete or reject them first, or untick them. Nothing was deleted.");
        }

        claimRepository.deleteAll(claims);
        claimRepository.flush();
        dataStructures.removeClaimsFromQueue(ids);   // Queue: deleted pending claims leave the review line

        List<String> codes = claims.stream().map(Claim::getClaimCode).toList();
        String shown = String.join(", ", codes.subList(0, Math.min(5, codes.size())))
                + (codes.size() > 5 ? " and " + (codes.size() - 5) + " more" : "");
        activityLogService.log(ActivityType.HISTORY_DELETED,
                "Deleted " + claims.size() + " claim record(s) from history: " + shown, admin);
        return claims.size();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(ClaimStatus status) {
        return claimRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveForClaimant(Student claimant) {
        return claimRepository.countByClaimantAndStatusIn(claimant, ACTIVE_STATUSES);
    }

    @Override
    @Transactional(readOnly = true)
    public void reloadQueue() {
        for (Claim claim : claimRepository.findByStatusOrderBySubmittedAtAsc(ClaimStatus.PENDING)) {
            dataStructures.enqueueClaim(claim);
        }
    }

    private Claim getOrThrow(Long claimId) {
        return claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found."));
    }
}