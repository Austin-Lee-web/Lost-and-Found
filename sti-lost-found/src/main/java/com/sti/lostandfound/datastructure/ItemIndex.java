package com.sti.lostandfound.datastructure;

import com.sti.lostandfound.model.Item;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * HASHMAP: a fast lookup index that finds an item by its database ID in constant average time.
 *
 * Used by the item-details and claim pages, so the app does not scan the whole list each time.
 */
public class ItemIndex {

    private final Map<Long, Item> itemsById = new HashMap<>();

    /** Adds or replaces the entry for this item's ID. */
    public void put(Item item) {
        if (item == null || item.getId() == null) {
            throw new IllegalArgumentException("Only saved items (with an ID) can be indexed.");
        }
        itemsById.put(item.getId(), item);
    }

    /** Returns the item with this ID, if it is indexed. */
    public Optional<Item> get(Long id) {
        return Optional.ofNullable(itemsById.get(id));
    }

    public boolean containsKey(Long id) {
        return itemsById.containsKey(id);
    }

    /** Removes the entry and returns it, if it existed. */
    public Optional<Item> remove(Long id) {
        return Optional.ofNullable(itemsById.remove(id));
    }

    public int size() {
        return itemsById.size();
    }
}
