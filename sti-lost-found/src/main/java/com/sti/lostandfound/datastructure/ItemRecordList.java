package com.sti.lostandfound.datastructure;

import com.sti.lostandfound.model.Item;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * ARRAYLIST: an ordered, in-memory list of item records.
 *
 * Used to hold the item snapshot that the Browse page filters and the Admin dashboard counts.
 * Demonstrates add, remove, update, and iterate.
 */
public class ItemRecordList implements Iterable<Item> {

    private final List<Item> records = new ArrayList<>();

    /** Adds an item to the end of the list. */
    public void add(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        records.add(item);
    }

    /** Removes the item with the given ID. Returns true if something was removed. */
    public boolean remove(Long id) {
        return records.removeIf(item -> Objects.equals(item.getId(), id));
    }

    /** Replaces the stored copy that has the same ID. Returns false if it is not in the list. */
    public boolean update(Item updated) {
        for (int i = 0; i < records.size(); i++) {
            if (Objects.equals(records.get(i).getId(), updated.getId())) {
                records.set(i, updated);
                return true;
            }
        }
        return false;
    }

    /** Returns every item that matches the predicate, in list order. */
    public List<Item> filter(Predicate<Item> predicate) {
        List<Item> matches = new ArrayList<>();
        for (Item item : records) {
            if (predicate.test(item)) {
                matches.add(item);
            }
        }
        return matches;
    }

    public int size() {
        return records.size();
    }

    public boolean isEmpty() {
        return records.isEmpty();
    }

    @Override
    public Iterator<Item> iterator() {
        return records.iterator();
    }
}
