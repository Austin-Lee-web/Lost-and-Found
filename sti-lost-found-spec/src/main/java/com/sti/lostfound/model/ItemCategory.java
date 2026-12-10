package com.sti.lostfound.model;

/**
 * The categories an item can have. The label is the text shown on the page.
 */
public enum ItemCategory {
    ID_CARD("ID Card"),
    ELECTRONICS("Electronics"),
    BAG("Bag"),
    CLOTHING("Clothing"),
    ACCESSORIES("Accessories"),
    DOCUMENT("Document"),
    OTHER("Other");

    private final String label;

    /** Constructor: each category gets its display label. */
    ItemCategory(String label) {
        this.label = label;
    }

    /** Returns the text shown to users, for example "ID Card". */
    public String getLabel() {
        return label;
    }
}
