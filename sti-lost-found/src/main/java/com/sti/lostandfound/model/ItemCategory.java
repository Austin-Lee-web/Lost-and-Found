package com.sti.lostandfound.model;

/**
 * Categories used by the Category filter and the report forms.
 */
public enum ItemCategory {
    ELECTRONICS("Electronics"),
    BAGS("Bags and Backpacks"),
    ACCESSORIES("Accessories"),
    IDENTIFICATION("ID Cards and Documents"),
    CLOTHING("Clothing"),
    STATIONERY("Stationery"),
    OTHER("Other");

    private final String label;

    ItemCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
