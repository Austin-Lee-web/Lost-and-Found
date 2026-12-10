package com.sti.lostfound.datastructure;

import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * WHAT THIS FILE DOES:
 * Keeps the four in-memory data structures in one place and keeps them in sync with the database.
 * Services call its methods every time an item, claim, or admin action changes. Spring creates one
 * shared instance of it.
 *
 * DITO PUMAPASOK: DSA - it holds all four structures: ArrayList (ItemRecordList), HashMap (ItemIndex),
 * Queue (PendingClaimQueue), and Stack (RecentActionStack). OOP - encapsulation (the fields are private
 * and final, and only the methods are public) and composition (this class is made of the four
 * structure objects).
 */

/**
 * Keeps the four in-memory data structures together and in sync with the database.
 * Services call these methods every time an item, claim, or admin action changes.
 * Spring creates one instance of this class, and every service shares it.
 */
@Component
public class DataStructureManager {

    private final ItemRecordList itemRecords = new ItemRecordList();   // DSA: ArrayList
    private final ItemIndex itemIndex = new ItemIndex();               // DSA: HashMap
    private final PendingClaimQueue claimQueue = new PendingClaimQueue(); // DSA: Queue
    private final RecentActionStack actionStack = new RecentActionStack(); // DSA: Stack

    /**
     * Fills the structures from the database when the app starts.
     * Inputs: all saved items, and the claims that are still PENDING, oldest first.
     */
    public void loadAll(List<Item> items, List<Claim> pendingClaims) {
        for (Item item : items) {
            addItem(item);
        }
        for (Claim claim : pendingClaims) {
            enqueueClaim(claim);
        }
    }

    /** Adds a new saved item to the list and the HashMap. */
    public void addItem(Item item) {
        itemRecords.add(item);
        itemIndex.put(item);
    }

    /** Updates an item in both the list and the HashMap after its status or details change. */
    public void updateItem(Item item) {
        itemRecords.replace(item);
        itemIndex.put(item);
    }

    /** Finds an item by id using the HashMap. Result: the item, or empty if not found. */
    public Optional<Item> findItem(Long id) {
        return itemIndex.find(id);
    }

    /** Browse search with a keyword only. Uses the ArrayList. */
    public List<Item> searchItems(String keyword) {
        return itemRecords.search(keyword);
    }

    /** Browse search with a keyword, category, and status. Uses the ArrayList. */
    public List<Item> searchItems(String keyword, ItemCategory category, ItemStatus status) {
        return itemRecords.search(keyword, category, status);
    }

    /** Adds a PENDING claim to the back of the review line. */
    public void enqueueClaim(Claim claim) {
        claimQueue.enqueue(claim);
    }

    /** Removes a claim from the review line, for example after it is approved or rejected. */
    public void removeClaim(Claim claim) {
        claimQueue.remove(claim);
    }

    /** Returns the next claim to review (the front of the queue), or empty if none are waiting. */
    public Optional<Claim> nextClaimToReview() {
        return claimQueue.peekNext();
    }

    /** Saves an admin action on top of the stack so it can be undone later. */
    public void recordAction(String description, Runnable undo) {
        actionStack.push(new AdminAction(description, undo));
    }

    /** Takes the newest admin action off the stack. Result: empty if there is nothing to undo. */
    public Optional<AdminAction> popAction() {
        return actionStack.pop();
    }

    /** Returns the newest actions for the dashboard, without removing them. */
    public List<AdminAction> recentActions(int limit) {
        return actionStack.recent(limit);
    }

    /** Removes an item from the list and the HashMap after it is deleted. */
    public void removeItem(Item item) {
        itemRecords.remove(item.getId());
        itemIndex.remove(item.getId());
    }

    /** Removes admin actions that mention a deleted item or claim, so Undo cannot restore them. */
    public void forgetActions(List<String> tokens) {
        actionStack.removeMentioning(tokens);
    }
}
