package com.sti.lostandfound.model;

/**
 * The two access levels in the system.
 */
public enum Role {
    STUDENT("Student"),
    ADMIN("Administrator");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
