package com.sti.lostandfound.repository;

import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.ItemStatus;
import com.sti.lostandfound.model.User;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Database access for lost and found items.
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    /** Finds an item by its readable code, such as ITM-1A2B3C4D. */
    Optional<Item> findByItemCode(String itemCode);

    boolean existsByItemCode(String itemCode);

    /** Items whose status is one of the given values. */
    List<Item> findByStatusIn(Collection<ItemStatus> statuses);

    long countByStatus(ItemStatus status);

    /** The five most recently reported items, for the dashboards. */
    List<Item> findTop5ByOrderByReportedAtDesc();

    /** Items reported by one user, newest first, for "My Reports". */
    List<Item> findByReporterOrderByReportedAtDesc(User reporter);

    long countByReporter(User reporter);
}
