package com.sti.lostfound.model;

/**
 * WHAT THIS FILE DOES:
 * Says whether a report is for a LOST item (the owner lost it) or a FOUND item (someone found it).
 * It is kept apart from ItemStatus, so the LOST and FOUND tags stay correct after an item is closed
 * or claimed.
 *
 * DITO PUMAPASOK: OOP - an enum, which is a fixed set of named values (type safety). DSA - none.
 */
public enum ReportType {
    LOST,
    FOUND
}
