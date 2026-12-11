package com.sti.lostfound.repository;

import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.ClaimStatus;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Database access for claims.
 */
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    /** All claims one item has, used when approving one claim rejects the others. */
    List<Claim> findByItem(Item item);

    /** One user's claims, newest first, for the My Activity page. */
    List<Claim> findByClaimantOrderBySubmittedAtDesc(User claimant);

    /** Claims with one status, oldest first. Used to rebuild the review queue at startup. */
    List<Claim> findByStatusOrderBySubmittedAtAsc(ClaimStatus status);

    /** True if this user already has a claim on this item with one of the given statuses. */
    boolean existsByItemAndClaimantAndStatusIn(Item item, User claimant, Collection<ClaimStatus> statuses);

    /** True if this user has made any claim. Used before deleting a user. */
    boolean existsByClaimant(User claimant);
}
