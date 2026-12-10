package com.sti.lostfound.service.impl;

import com.sti.lostfound.datastructure.DataStructureManager;
import com.sti.lostfound.model.ActivityType;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.User;
import com.sti.lostfound.repository.ItemRepository;
import com.sti.lostfound.service.ActivityLogService;
import com.sti.lostfound.service.ItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * OOP: Abstraction in use - implements the ItemService contract.
 * Saves reports, keeps the ArrayList and HashMap in sync, and writes audit lines.
 */
@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final DataStructureManager data;
    private final ActivityLogService activityLog;

    /** Constructor injection: Spring provides the repository, the shared data structures, and the log. */
    public ItemServiceImpl(ItemRepository itemRepository, DataStructureManager data,
                           ActivityLogService activityLog) {
        this.itemRepository = itemRepository;
        this.data = data;
        this.activityLog = activityLog;
    }

    /**
     * Saves a new report. The Item constructor checks the required fields and the date.
     * After saving, the item is added to the ArrayList and HashMap.
     */
    @Override
    @Transactional
    public Item report(ItemStatus status, String name, ItemCategory category, String description,
                       String location, LocalDate occurredDate, String contactInfo,
                       String identifyingFeatures, String custodyLocation, String imagePath, User reporter) {
        Item item = new Item(name, category, status, description, location,
                occurredDate, contactInfo, reporter);
        item.setIdentifyingFeatures(identifyingFeatures);
        item.setCustodyLocation(custodyLocation);   // required when the status is FOUND
        item.setImagePath(imagePath);
        Item saved = itemRepository.save(item);     // the database gives the item its id here
        data.addItem(saved);                        // keep the in-memory structures in sync
        activityLog.log(ActivityType.ITEM_REPORTED,
                "Reported " + status + " item " + saved.getTicketNumber() + " (" + saved.getName() + ")", reporter);
        return saved;
    }

    /** Finds an item through the HashMap, which is instant (no loop). */
    @Override
    public Optional<Item> findById(Long id) {
        return data.findItem(id);
    }

    /** OOP: Method overloading - keyword only. */
    @Override
    public List<Item> search(String keyword) {
        return data.searchItems(keyword);
    }

    /** OOP: Method overloading - keyword plus optional category and status filters. */
    @Override
    public List<Item> search(String keyword, ItemCategory category, ItemStatus status) {
        return data.searchItems(keyword, category, status);
    }

    /** Returns one student's reports from the database, newest first. */
    @Override
    @Transactional(readOnly = true)
    public List<Item> reportsOf(User reporter) {
        return itemRepository.findByReporterOrderByReportedAtDesc(reporter);
    }

    /**
     * The admin moves an item to a new status. CLAIMED and RETURNED are NOT allowed here,
     * because the claim process sets them. This stops manual changes from skipping the rules.
     */
    @Override
    @Transactional
    public Item changeStatus(Long itemId, ItemStatus next, User actor) {
        if (next == ItemStatus.CLAIMED || next == ItemStatus.RETURNED) {
            throw new IllegalStateException(
                    "CLAIMED and RETURNED are set automatically by the claim process.");
        }
        Item item = getOrThrow(itemId);
        ItemStatus before = item.getStatus();
        item.changeStatus(next);                    // ItemStatus checks that the move is allowed
        Item saved = itemRepository.save(item);
        data.updateItem(saved);
        activityLog.log(ActivityType.ITEM_STATUS_CHANGED,
                saved.getTicketNumber() + " changed from " + before + " to " + next, actor);
        return saved;
    }

    /**
     * The owner cancels their own LOST report. Only the reporter can do this, and only while
     * the item is still LOST. The status becomes CLOSED.
     */
    @Override
    @Transactional
    public Item cancelLostReport(Long itemId, User actor) {
        Item item = getOrThrow(itemId);
        if (!item.isReportedBy(actor)) {
            throw new IllegalStateException("Only the student who reported this item can cancel the report.");
        }
        item.changeStatus(ItemStatus.CLOSED);       // LOST -> CLOSED, checked by ItemStatus
        Item saved = itemRepository.save(item);
        data.updateItem(saved);
        activityLog.log(ActivityType.ITEM_CANCELLED,
                "Owner cancelled lost report " + saved.getTicketNumber(), actor);
        return saved;
    }

    /** Loads an item from the database by id, or throws a clear message if it is missing. */
    private Item getOrThrow(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("That item could not be found."));
    }
}
