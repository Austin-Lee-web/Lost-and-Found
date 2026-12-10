package com.sti.lostfound.service;

import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * WHAT THIS FILE DOES:
 * The CONTRACT (list of rules) for everything about items: reporting, finding,
 * searching, and changing status. It only lists the methods. ItemServiceImpl does the work.
 *
 * DITO PUMAPASOK: OOP - Abstraction (controllers call this interface and never touch
 * the repository), and Method Overloading (the two search() methods).
 * DSA - findById() uses the HashMap, and search() uses the ArrayList.
 */
public interface ItemService {

    /**
     * Saves a new LOST or FOUND report. Every input is checked by the Item class.
     * custodyLocation is required for FOUND items (where the item is kept now).
     * Returns the saved item with its ticket number.
     */
    Item report(ItemStatus status, String name, ItemCategory category, String description,
                String location, LocalDate occurredDate, String contactInfo,
                String identifyingFeatures, String custodyLocation, String imagePath, String secretMark,
                User reporter);

    /** Finds an item by id using the HashMap (fast lookup). Returns it, or empty if not found. */
    Optional<Item> findById(Long id);

    /**
     * OOP: METHOD OVERLOADING - search with a keyword only.
     * A blank keyword matches everything.
     */
    List<Item> search(String keyword);

    /**
     * OOP: METHOD OVERLOADING - the same search name, but with extra filters.
     * Any filter can be null to skip it.
     */
    List<Item> search(String keyword, ItemCategory category, ItemStatus status);

    /** Returns one student's reports, newest first, for the My Activity page. */
    List<Item> reportsOf(User reporter);

    /**
     * Moves an item to a new status (used by the admin). The move must be allowed by ItemStatus.
     * CLAIMED and RETURNED cannot be set here, because only the claim process sets them.
     */
    Item changeStatus(Long itemId, ItemStatus next, User actor);

    /**
     * The owner cancels their own LOST report, for example after finding the item.
     * Only the reporter can do this, and only while the item is still LOST.
     */
    Item cancelLostReport(Long itemId, User actor);
}
