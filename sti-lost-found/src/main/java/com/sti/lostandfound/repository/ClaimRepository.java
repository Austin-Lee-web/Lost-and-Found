package com.sti.lostandfound.repository;

import com.sti.lostandfound.model.Claim;
import com.sti.lostandfound.model.ClaimStatus;
import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.Student;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Database access for claims.
 */
@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    /** Finds a claim by its readable code, such as CLM-9F8E7D6C. */
    Optional<Claim> findByClaimCode(String claimCode);

    /** Claims with one status, oldest first. The admin review queue uses this order (first in, first out). */
    List<Claim> findByStatusOrderBySubmittedAtAsc(ClaimStatus status);

    /** All claims made by one student, newest first. */
    List<Claim> findByClaimantOrderBySubmittedAtDesc(Student claimant);

    /** Used to block duplicate active claims by the same student for the same item. */
    boolean existsByItemAndClaimantAndStatusIn(Item item, Student claimant,
                                               Collection<ClaimStatus> statuses);

    /** Used to make sure only one claim can return an item. */
    boolean existsByItemAndStatusIn(Item item, Collection<ClaimStatus> statuses);

    long countByStatus(ClaimStatus status);

    /** Active claims (PENDING or APPROVED) for one student, for the dashboard. */
    long countByClaimantAndStatusIn(Student claimant, Collection<ClaimStatus> statuses);

    /** Every claim on one item. Used to reject competing claims after an approval. */
    List<Claim> findByItem(Item item);

    /** True if any claim exists for this item. Used before an item can be deleted. */
    boolean existsByItem(Item item);

    /** Total number of claims a student has made. Used before an account can be deleted. */
    long countByClaimant(Student claimant);

    /** The five most recent claims, for the admin dashboard. */
    List<Claim> findTop5ByOrderBySubmittedAtDesc();
}
