package com.sti.lostandfound.service;

import com.sti.lostandfound.dto.ItemSearchCriteria;
import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.ItemCategory;
import com.sti.lostandfound.model.ItemStatus;
import com.sti.lostandfound.model.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Operations on lost and found items.
 * ABSTRACTION: controllers and other services depend on this interface, not on the implementation.
 */
public interface ItemService {

    List<Item> findAll();

    /** Items that match every filter in the criteria, newest first. */
    List<Item> search(ItemSearchCriteria criteria);

    Optional<Item> findById(Long itemId);

    /** Items reported by one user, newest first. */
    List<Item> findReportsBy(User reporter);

    /** The five most recently reported items. */
    List<Item> findRecent();

    /** Creates a LOST or FOUND report and returns the saved item. */
    Item reportItem(ItemStatus reportType, String name, ItemCategory category, String description,
                    LocalDate occurredDate, String location, String identifyingFeatures,
                    String contactInfo, User reporter);

    /** Updates the editable details of an item. The status is changed through changeStatus(). */
    Item updateItem(Long itemId, String name, ItemCategory category, String description,
                    LocalDate occurredDate, String location, String identifyingFeatures,
                    String contactInfo, User actor);

    /** Moves an item to a new status if the transition is allowed. */
    Item changeStatus(Long itemId, ItemStatus newStatus, User actor);

    /**
     * Cancels a LOST report. Only the student who reported the item may cancel it,
     * and only while it is still LOST.
     */
    Item cancelReport(Long itemId, User actor);

    void attachImage(Long itemId, String imagePath);

    /** Deletes an item that has no claims. */
    void deleteItem(Long itemId, User actor);

    /**
     * Delete History: permanently deletes the selected item records together with their claims
     * (a claim cannot exist without its item). User accounts are never touched.
     * Returns the number of items deleted.
     */
    int deleteItemHistory(List<Long> itemIds, User admin);

    long countByStatus(ItemStatus status);

    long countAll();

    /** Loads every saved item into the data structures. Called once at startup. */
    void reloadIndex();
}