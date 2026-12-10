package com.sti.lostfound.service;

import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.User;

/**
 * WHAT THIS FILE DOES:
 * The contract for deleting items. Deleting removes the item, its claims, and its entries in the
 * in-memory structures and the Undo stack. The History page keeps a line about each deletion.
 *
 * DITO PUMAPASOK: OOP - abstraction (ItemServiceImpl and ClaimServiceImpl depend only on this
 * interface). DSA - the delete also removes the item from the ArrayList and HashMap, the claim from
 * the Queue, and the matching actions from the Stack.
 */
public interface ItemDeletionService {

    /**
     * Deletes an item and its claims. Deleting a LOST report also deletes every FOUND report
     * linked to it, together with their claims.
     */
    void delete(Item item, User actor, String reason);
}
