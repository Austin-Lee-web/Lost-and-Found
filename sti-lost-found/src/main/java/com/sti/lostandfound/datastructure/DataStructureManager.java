package com.sti.lostandfound.datastructure;

import com.sti.lostandfound.model.Claim;
import com.sti.lostandfound.model.Item;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import org.springframework.stereotype.Component;

/**
 * Keeps the four data structures in one place, so the services use them through a single class.
 * Spring creates one shared instance of this class when the app starts (@Component).
 */
@Component
public class DataStructureManager {

    private final ItemRecordList itemRecords = new ItemRecordList();                      // ArrayList
    private final ItemIndex itemIndex = new ItemIndex();                                  // HashMap
    private final PendingClaimQueue claimQueue = new PendingClaimQueue();                 // Queue
    private final RecentActionStack<AdminAction> adminActions = new RecentActionStack<>(); // Stack

    // ---------- ArrayList and HashMap: items ----------

    /** Adds the item to the list and the index, or replaces the old copy if it is already there. */
    public synchronized void indexItem(Item item) {
        itemIndex.put(item);
        if (!itemRecords.update(item)) {
            itemRecords.add(item);
        }
    }

    /** Removes the item from both the list and the index. */
    public synchronized void removeItem(Long itemId) {
        itemRecords.remove(itemId);
        itemIndex.remove(itemId);
    }

    /** Fast lookup by ID through the HashMap. */
    public synchronized Optional<Item> findIndexedItem(Long itemId) {
        return itemIndex.get(itemId);
    }

    /** Filters the ArrayList with a predicate. */
    public synchronized List<Item> filterItems(Predicate<Item> predicate) {
        return itemRecords.filter(predicate);
    }

    // ---------- Queue: pending claims ----------

    /** Puts a new claim at the back of the review line. */
    public synchronized void enqueueClaim(Claim claim) {
        claimQueue.offer(claim);
    }

    /** Takes the oldest claim from the line, or empty if the line is empty. */
    public synchronized Optional<Claim> dequeueClaim() {
        return claimQueue.poll();
    }

    /** Looks at the oldest claim without removing it. */
    public synchronized Optional<Claim> peekClaim() {
        return claimQueue.peek();
    }

    /** Removes deleted claims from the review line so the waiting count stays correct. */
    public synchronized int removeClaimsFromQueue(Collection<Long> claimIds) {
        return claimQueue.removeByIds(claimIds);
    }

    /** Number of claims waiting in the review line. */
    public synchronized int pendingClaimCount() {
        return claimQueue.size();
    }

    // ---------- Stack: recent administrative actions ----------

    /** Records an action on top of the stack. */
    public synchronized void recordAction(AdminAction action) {
        adminActions.push(action);
    }

    /** Returns the newest actions first, up to the limit. */
    public synchronized List<AdminAction> recentActions(int limit) {
        return adminActions.recent(limit);
    }

    /** Removes recent actions that match the condition (their audit-trail entries were deleted). */
    public synchronized int forgetActions(Predicate<AdminAction> condition) {
        return adminActions.removeIf(condition);
    }

    /** Removes the newest action from the stack (the undo step). */
    public synchronized Optional<AdminAction> undoLastAction() {
        return adminActions.pop();
    }
}
