package com.sti.lostandfound.dto;

import com.sti.lostandfound.model.ItemCategory;
import com.sti.lostandfound.model.ItemStatus;
import java.time.LocalDate;

/**
 * The filters from the Browse page. Any field can be null, which means "do not filter by this".
 * A record is used because its values never change after it is created.
 */
public record ItemSearchCriteria(
        String keyword,
        ItemCategory category,
        ItemStatus status,
        LocalDate fromDate,
        LocalDate toDate,
        String location) {

    /** True when no filter was chosen at all. */
    public boolean isEmpty() {
        return isBlank(keyword) && category == null && status == null
                && fromDate == null && toDate == null && isBlank(location);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
