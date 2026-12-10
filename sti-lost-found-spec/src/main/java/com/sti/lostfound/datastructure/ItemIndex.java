package com.sti.lostfound.datastructure;

import com.sti.lostfound.model.Item;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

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
}
