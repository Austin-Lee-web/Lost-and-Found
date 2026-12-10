package com.sti.lostfound.service;

import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * OOP: Abstraction - the rules for reporting, finding, and changing items.
 * Controllers call this interface. They never touch the repository directly.
 */
public interface ItemService {

    /**
     * Saves a new LOST or FOUND report. Every input is checked by the Item class.
     * Result: the saved item, with its ticket number.
     */
    Item report(ItemStatus status, String name, ItemCategory category, String description,
                String location, LocalDate occurredDate, String contactInfo,
                String identifyingFeatures, String imagePath, User reporter);

    /** Finds an item by id using the HashMap. Result: the item, or empty if not found. */
    Optional<Item> findById(Long id);

    /**
     * OOP: Method overloading - search with a keyword only.
     * Input: a keyword (blank matches everything). Result: matching items.
     */
    List<Item> search(String keyword);

    /**
     * OOP: Method overloading - search with a keyword, a category, and a status.
     * Any filter can be null to skip it.
     */
    List<Item> search(String keyword, ItemCategory category, ItemStatus status);

    /**
     * Moves an item to a new status (used by the admin). The move must be allowed by ItemStatus.
     * Result: the updated item.
     */
    Item changeStatus(Long itemId, ItemStatus next, User actor);

    /**
     * The owner cancels their own LOST report, for example after finding the item.
     * Only the reporter can do this, and only while the item is still LOST.
     */
    Item cancelLostReport(Long itemId, User actor);
}
