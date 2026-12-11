package com.sti.lostfound.datastructure;

import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * WHAT THIS FILE DOES:
 * Wraps an ArrayList of every item so the Browse page can search and filter them.
 *
 * DITO PUMAPASOK: DSA - ArrayList with a linear search (each item is checked once in a loop).
 * OOP - method overloading: search(keyword) calls search(keyword, category, status) with null filters,
 * and all() returns a copy so callers cannot change the real list (encapsulation).
 */

/**
 * DSA: ArrayList - keeps every item in memory so the Browse page can search and filter quickly.
 * Each item is checked one by one in a loop (a linear search), which is fine for a small school system.
 */
public class ItemRecordList {

    // DSA: ArrayList - a resizable list. Items are added to the end.
    private final List<Item> items = new ArrayList<>();

    /** Adds a new item to the end of the list. */
    public void add(Item item) {
        items.add(item);
    }

    /**
     * Replaces the old copy of an item with the updated one (matched by id).
     * If the item is not in the list yet, it is added.
     */
    public void replace(Item updated) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(updated.getId())) {
                items.set(i, updated);   // DSA: ArrayList set() replaces one slot
                return;
            }
        }
        items.add(updated);
    }

    /** Removes the item with this id from the list (used after a delete). */
    public void remove(Long id) {
        items.removeIf(item -> item.getId().equals(id));
    }

    /** Returns a copy of all items, so callers cannot change the real list. */
    public List<Item> all() {
        return List.copyOf(items);
    }

    // OOP CONCEPT: METHOD OVERLOADING
    // WHERE: ItemRecordList.java, the two methods named search()
    // CONNECTION: ItemServiceImpl.search() and DataStructureManager.searchItems() have the same two versions.
    // EXPLANATION: Both methods have the same name but different parameters. The short one calls
    // the long one with null filters, so the search loop is written only once.
    /**
     * OOP: Method overloading - search with a keyword only.
     * Input: a keyword (may be null or blank to match everything). Result: matching items.
     */
    public List<Item> search(String keyword) {
        return search(keyword, null, null);
    }

    /**
     * OOP: Method overloading - search with a keyword, a category, and a status.
     * Each filter is optional: pass null to skip it.
     * Input: keyword, category, status. Result: items that match every filter that was given.
     */
    public List<Item> search(String keyword, ItemCategory category, ItemStatus status) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<Item> result = new ArrayList<>();
        for (Item item : items) {   // DSA: loop through every item once
            boolean matchesText = needle.isEmpty()
                    || item.getName().toLowerCase(Locale.ROOT).contains(needle)
                    || item.getDescription().toLowerCase(Locale.ROOT).contains(needle)
                    || item.getLocation().toLowerCase(Locale.ROOT).contains(needle);
            boolean matchesCategory = category == null || item.getCategory() == category;
            boolean matchesStatus = status == null || item.getStatus() == status;
            if (matchesText && matchesCategory && matchesStatus) {
                result.add(item);
            }
        }
        return result;
    }
}
