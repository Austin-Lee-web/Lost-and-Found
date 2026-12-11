package com.sti.lostfound.service.impl;

import com.sti.lostfound.datastructure.DataStructureManager;
import com.sti.lostfound.model.ActivityType;
import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ReportType;
import com.sti.lostfound.model.User;
import com.sti.lostfound.repository.ClaimRepository;
import com.sti.lostfound.repository.ItemRepository;
import com.sti.lostfound.service.ActivityLogService;
import com.sti.lostfound.service.ItemDeletionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * WHAT THIS FILE DOES:
 * Deletes items for real. It removes claims first (they point to items), then the item, then the
 * matching entries in the ArrayList, HashMap, Queue, and Stack. A History line is written each time.
 *
 * DITO PUMAPASOK: OOP - abstraction (this class implements ItemDeletionService). DSA - the item is
 * removed from the ArrayList and HashMap, the claim from the Queue, and the Stack entries that
 * mention the deleted records are removed so Undo cannot bring them back.
 */
@Service
public class ItemDeletionServiceImpl implements ItemDeletionService {

    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final DataStructureManager data;
    private final ActivityLogService activityLog;

    /** Constructor injection: Spring provides every dependency. */
    public ItemDeletionServiceImpl(ItemRepository itemRepository, ClaimRepository claimRepository,
                                   DataStructureManager data, ActivityLogService activityLog) {
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.data = data;
        this.activityLog = activityLog;
    }

    // CONNECTION FLOW:
    // Called by ItemServiceImpl.deleteItem() (admin delete) and ItemServiceImpl.cancelLostReport()
    // (owner cancel), and by ClaimServiceImpl.completeClaim() (auto-delete after handover).
    // Each removeOne() call changes the database first, then the in-memory structures (ArrayList,
    // HashMap, Queue, Stack) through DataStructureManager.
    /** Deletes the linked FOUND reports first when the item is a LOST report, then the item itself. */
    @Override
    @Transactional
    public void delete(Item item, User actor, String reason) {
        if (item.getReportType() == ReportType.LOST) {
            for (Item found : itemRepository.findByMatchedLost(item)) {
                removeOne(found, actor, reason);
            }
        }
        removeOne(item, actor, reason);
    }

    /** Removes one item, its claims, and every trace of them in memory. */
    private void removeOne(Item item, User actor, String reason) {
        List<String> tokens = new ArrayList<>();
        tokens.add(item.getTicketNumber());              // Stack entries mention the ticket
        for (Claim claim : claimRepository.findByItem(item)) {
            tokens.add("claim #" + claim.getId());        // and the claim number
            data.removeClaim(claim);                      // DSA: out of the Queue
            claimRepository.delete(claim);
        }
        data.removeItem(item);                            // DSA: out of the ArrayList and HashMap
        data.forgetActions(tokens);                       // DSA: out of the Stack
        itemRepository.delete(item);
        activityLog.log(ActivityType.ITEM_DELETED,
                "Deleted " + item.getTicketNumber() + " (" + item.getName() + "): " + reason, actor);
    }
}
