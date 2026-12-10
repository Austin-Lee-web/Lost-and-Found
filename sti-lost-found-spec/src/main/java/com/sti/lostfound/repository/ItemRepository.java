package com.sti.lostfound.repository;

import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Database access for items. Spring creates the SQL from the method names.
 */
public interface ItemRepository extends JpaRepository<Item, Long> {

    /** Finds an item by its ticket number, for example LF-3FA92C1B. */
    Optional<Item> findByTicketNumber(String ticketNumber);

    /** True if this user has reported at least one item. Used before deleting a user. */
    boolean existsByReporter(User reporter);

    /** The FOUND reports that were matched with one LOST report. */
    List<Item> findByMatchedLost(Item lost);

    /** One student's reports, newest first, for the My Activity page. */
    List<Item> findByReporterOrderByReportedAtDesc(User reporter);
}
