package com.sti.lostandfound.controller;

import com.sti.lostandfound.dto.ItemSearchCriteria;
import com.sti.lostandfound.model.ActivityType;
import com.sti.lostandfound.model.ClaimStatus;
import com.sti.lostandfound.model.ItemCategory;
import com.sti.lostandfound.model.ItemStatus;
import com.sti.lostandfound.model.Role;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Turns the text from search forms into the types the services expect.
 * A blank or unknown value becomes null, which means "no filter".
 */
public final class SearchParams {

    private SearchParams() {
    }

    public static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public static ItemCategory category(String value) {
        return parse(value, ItemCategory.class);
    }

    public static ItemStatus itemStatus(String value) {
        return parse(value, ItemStatus.class);
    }

    public static ClaimStatus claimStatus(String value) {
        return parse(value, ClaimStatus.class);
    }

    public static ActivityType activityType(String value) {
        return parse(value, ActivityType.class);
    }

    public static Role role(String value) {
        return parse(value, Role.class);
    }

    public static LocalDate date(String value) {
        String text = clean(value);
        if (text == null) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    public static ItemSearchCriteria itemCriteria(String keyword, String category, String status,
                                                  String fromDate, String toDate, String location) {
        return new ItemSearchCriteria(
                clean(keyword),
                category(category),
                itemStatus(status),
                date(fromDate),
                date(toDate),
                clean(location));
    }

    private static <E extends Enum<E>> E parse(String value, Class<E> type) {
        String text = clean(value);
        if (text == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, text);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
