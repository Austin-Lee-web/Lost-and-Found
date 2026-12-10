package com.sti.lostfound.service.impl;

import com.sti.lostfound.datastructure.DataStructureManager;
import com.sti.lostfound.model.ActivityType;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.User;
import com.sti.lostfound.repository.ItemRepository;
import com.sti.lostfound.service.ActivityLogService;
import com.sti.lostfound.service.ItemDeletionService;
import com.sti.lostfound.service.ItemService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * WHAT THIS FILE DOES:
 * The WORKING version of ItemService. It saves reports to the database, keeps the
 * in-memory data structures (ArrayList and HashMap) in sync, and writes audit lines
 * to the History page.
 *
 * DITO PUMAPASOK: OOP - Abstraction in use (this class "implements" ItemService), and
 * Method Overloading (the two search() methods). DSA - the HashMap lookup in findById(),
 * the ArrayList search, and the History log.
 *
 * @Service tells Spring to create one object of this class and share it.
 */
@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;   // talks to the database
    private final DataStructureManager data;       // the in-memory ArrayList / HashMap
    private final ActivityLogService activityLog;  // writes the History lines
    private final PasswordEncoder passwordEncoder; // hashes the secret marks
    private final ItemDeletionService deletion;    // deletes items and their claims

    /** Constructor injection: Spring gives this class the three objects it needs. */
    public ItemServiceImpl(ItemRepository itemRepository, DataStructureManager data,
                           ActivityLogService activityLog, PasswordEncoder passwordEncoder,
                           ItemDeletionService deletion) {
        this.itemRepository = itemRepository;
        this.data = data;
        this.activityLog = activityLog;
        this.passwordEncoder = passwordEncoder;
        this.deletion = deletion;
    }

    /**
     * Saves a new report. Steps:
     * 1) The Item constructor checks the required fields.
     * 2) Optional fields and the photo name are set.
     * 3) The item is saved to the database and added to the in-memory structures.
     * 4) A History line is written.
     * @Transactional: if any step fails, the whole save is undone.
     */
    @Override
    @Transactional
    public Item report(ItemStatus status, String name, ItemCategory category, String description,
                       String location, LocalDate occurredDate, String contactInfo,
                       String identifyingFeatures, String custodyLocation, String imagePath, String secretMark,
                       User reporter) {
        Item item = new Item(name, category, status, description, location,
                occurredDate, contactInfo, reporter);
        item.setIdentifyingFeatures(identifyingFeatures);
        item.setCustodyLocation(custodyLocation);   // required when the status is FOUND
        item.setImagePath(imagePath);
        // Secret mark: required for FOUND items. Only the hash is stored, never the typed text.
        boolean noMark = secretMark == null || secretMark.isBlank();
        if (status == ItemStatus.FOUND && noMark) {
            throw new IllegalArgumentException("Please set a secret mark for the found item.");
        }
        if (!noMark) {
            item.setSecretMarkHash(passwordEncoder.encode(secretMark.trim()));
        }
        Item saved = itemRepository.save(item);     // the database gives the item its id here
        data.addItem(saved);                        // keep the in-memory structures in sync
        activityLog.log(ActivityType.ITEM_REPORTED,
                "Reported " + status + " item " + saved.getTicketNumber() + " (" + saved.getName() + ")", reporter);
        return saved;
    }

    /** Finds an item through the HashMap, which is instant (no loop through the list). */
    @Override
    public Optional<Item> findById(Long id) {
        return data.findItem(id);
    }

    /** OOP: Method overloading - keyword only. Searches the in-memory ArrayList. */
    @Override
    public List<Item> search(String keyword) {
        return data.searchItems(keyword);
    }

    /** OOP: Method overloading - keyword plus optional category and status filters. */
    @Override
    public List<Item> search(String keyword, ItemCategory category, ItemStatus status) {
        return data.searchItems(keyword, category, status);
    }

    /**
     * Returns one student's reports from the database, newest first.
     * readOnly = true means this method only reads, so the database can work faster.
     */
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
        ItemStatus before = item.getStatus();       // remember the old status for the log
        item.changeStatus(next);                    // ItemStatus checks that the move is allowed
        Item saved = itemRepository.save(item);     // write the change to the database
        data.updateItem(saved);                     // update the in-memory copy too
        activityLog.log(ActivityType.ITEM_STATUS_CHANGED,
                saved.getTicketNumber() + " changed from " + before + " to " + next, actor);
        return saved;
    }

    /**
     * The owner cancels their own LOST report. Only the reporter can do this, and only while
     * the item is still LOST. Real-life rule: once the owner found the item themselves, the
     * report is no longer needed, so it is deleted (with any linked found reports) and
     * disappears from Browse Items right away.
     */
    @Override
    @Transactional
    public Item cancelLostReport(Long itemId, User actor) {
        Item item = getOrThrow(itemId);
        // Security check: only the student who reported the item may cancel it.
        if (!item.isReportedBy(actor)) {
            throw new IllegalStateException("Only the student who reported this item can cancel the report.");
        }
        item.changeStatus(ItemStatus.CLOSED);       // LOST -> CLOSED; also checks that the item is still LOST
        activityLog.log(ActivityType.ITEM_CANCELLED,
                "Owner cancelled lost report " + item.getTicketNumber(), actor);
        deletion.delete(item, actor, "owner cancelled the lost report");   // removes it everywhere
        return item;
    }

    /**
     * Helper: loads an item from the database by id, or throws an error with a clear message.
     * Private, so only this class uses it.
     */
    private Item getOrThrow(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("That item could not be found."));
    }

    /**
     * Connects a FOUND report to the LOST report it matches. Only an open LOST report and a FOUND
     * report that is not linked yet can be connected.
     */
    @Override
    @Transactional
    public Item linkFoundReport(Long foundId, Long lostId, User actor) {
        Item found = getOrThrow(foundId);
        Item lost = getOrThrow(lostId);
        if (!lost.isLostReport() || lost.getStatus() != ItemStatus.LOST) {
            throw new IllegalStateException("That lost report is no longer open.");
        }
        if (found.getStatus() != ItemStatus.FOUND || found.getId().equals(lost.getId())) {
            throw new IllegalStateException("Only a FOUND report can be linked to a lost report.");
        }
        found.setMatchedLost(lost);
        Item saved = itemRepository.save(found);
        data.updateItem(saved);
        activityLog.log(ActivityType.FOUND_REPORT_LINKED,
                saved.getTicketNumber() + " linked to lost report " + lost.getTicketNumber(), actor);
        return saved;
    }

    /** Returns the FOUND reports matched with one LOST report, read from the database. */
    @Override
    @Transactional(readOnly = true)
    public List<Item> foundReportsOf(Item lost) {
        return itemRepository.findByMatchedLost(lost);
    }

    /** Admin deletes an item, with the rules in ItemDeletionService. */
    @Override
    @Transactional
    public void deleteItem(Long itemId, User actor) {
        deletion.delete(getOrThrow(itemId), actor, "deleted by admin");
    }
}
