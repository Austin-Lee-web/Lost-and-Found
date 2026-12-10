package com.sti.lostfound.model;

/**
 * One sidebar link: a label and the page it opens.
 * A record is a small class whose values cannot change after it is created.
 * Used by User.getMenuLinks() so each role gets its own menu (OOP: Polymorphism).
 */
public record MenuLink(String label, String url) {
}
