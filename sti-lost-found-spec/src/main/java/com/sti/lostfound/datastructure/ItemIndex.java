package com.sti.lostfound.datastructure;

import com.sti.lostfound.model.Item;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * WHAT THIS FILE DOES:
 * Stores items in a HashMap keyed by item id, so one item can be found without looping through the list.
 * Used by the Item Details page.
 *
 * DITO PUMAPASOK: DSA - HashMap, with an average lookup time of O(1). OOP - encapsulation (the map is
 * private, and find() returns an Optional, so an empty result is handled safely).
 */

/**
 * DSA: HashMap - finds one item by its id instantly, without looping through the list.
 * Used by the Item Details page.
 */
public class ItemIndex {

    // DSA: HashMap - key is the item id, value is the item.
    private final Map<Long, Item> byId = new HashMap<>();

    /** Stores the item under its id, replacing any older copy with the same id. */
    public void put(Item item) {
        byId.put(item.getId(), item);
    }

    /** Looks up an item by id. Result: the item, or empty if it does not exist. */
    public Optional<Item> find(Long id) {
        return Optional.ofNullable(byId.get(id));
    }

    /** Removes the item with this id from the HashMap (used after a delete). */
    public void remove(Long id) {
        byId.remove(id);
    }
}
