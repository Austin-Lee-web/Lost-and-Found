package com.sti.lostandfound.controller;

import com.sti.lostandfound.dto.ItemSearchCriteria;
import com.sti.lostandfound.exception.ResourceNotFoundException;
import com.sti.lostandfound.model.ActivityLog;
import com.sti.lostandfound.model.ActivityType;
import com.sti.lostandfound.model.Claim;
import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.User;
import com.sti.lostandfound.security.CustomUserDetails;
import com.sti.lostandfound.service.ActivityLogService;
import com.sti.lostandfound.service.ClaimService;
import com.sti.lostandfound.service.ItemService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** History and Records page: item records, claim history, the audit trail (view only), and Delete History. */
@Controller
public class AdminHistoryController {

    private final ItemService itemService;
    private final ClaimService claimService;
    private final ActivityLogService activityLogService;

    public AdminHistoryController(ItemService itemService, ClaimService claimService,
                                  ActivityLogService activityLogService) {
        this.itemService = itemService;
        this.claimService = claimService;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/admin/history")
    public String history(@RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String type,
                          @RequestParam(required = false) String from,
                          @RequestParam(required = false) String to,
                          @RequestParam(required = false) String selectAll,
                          Model model) {
        String cleanKeyword = SearchParams.clean(keyword);
        String needle = cleanKeyword == null ? "" : cleanKeyword.toLowerCase(Locale.ROOT);
        LocalDate fromDate = SearchParams.date(from);
        LocalDate toDate = SearchParams.date(to);
        ActivityType selectedType = SearchParams.activityType(type);

        List<Item> items = itemService.search(
                new ItemSearchCriteria(cleanKeyword, null, null, fromDate, toDate, null));

        List<Claim> claims = claimService.search(cleanKeyword, null).stream()
                .filter(claim -> inRange(claim.getSubmittedAt().toLocalDate(), fromDate, toDate))
                .toList();

        List<ActivityLog> activities = activityLogService.findAll().stream()
                .filter(entry -> selectedType == null || entry.getType() == selectedType)
                .filter(entry -> inRange(entry.getOccurredAt().toLocalDate(), fromDate, toDate))
                .filter(entry -> needle.isEmpty()
                        || entry.getDescription().toLowerCase(Locale.ROOT).contains(needle)
                        || (entry.getActor() != null
                            && entry.getActor().getFullName().toLowerCase(Locale.ROOT).contains(needle)))
                .toList();

        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("type", type);
        model.addAttribute("selectedType", selectedType);
        model.addAttribute("from", from == null ? "" : from);
        model.addAttribute("to", to == null ? "" : to);
        model.addAttribute("activityTypes", ActivityType.values());
        model.addAttribute("items", items);
        model.addAttribute("claims", claims);
        model.addAttribute("activities", activities);
        // Delete History "Select all": only items and claims can be bulk-deleted. The audit trail cannot.
        model.addAttribute("selectAll",
                selectAll != null && List.of("items", "claims").contains(selectAll) ? selectAll : "");
        return "admin/history";
    }

    /**
     * Delete History: deletes the records the administrator ticked in ONE section of the page.
     * section = "items" or "claims". The audit trail (section "activities") can never be deleted.
     * Only /admin/** can reach this (SecurityConfig).
     * The "confirmed" value is sent only by the "Confirm Delete" button inside the confirmation box,
     * so nothing is deleted without it.
     * After deleting, the page reloads with the same filters and shows a success or error message.
     */
    @PostMapping("/admin/history/delete")
    public String deleteHistory(@RequestParam String section,
                                @RequestParam(name = "ids", required = false) List<Long> ids,
                                @RequestParam(required = false) String confirmed,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String type,
                                @RequestParam(required = false) String from,
                                @RequestParam(required = false) String to,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirect) {
        // Keep the filters the administrator was using when the page reloads.
        addIfPresent(redirect, "keyword", keyword);
        addIfPresent(redirect, "type", type);
        addIfPresent(redirect, "from", from);
        addIfPresent(redirect, "to", to);

        if ("activities".equals(section)) {
            redirect.addFlashAttribute("errorMessage",
                    "The audit trail cannot be deleted. It keeps a permanent record of admin actions.");
            return "redirect:/admin/history#activities-history";
        }
        if (!"yes".equals(confirmed)) {
            redirect.addFlashAttribute("errorMessage", "Nothing was deleted because the deletion was not confirmed.");
            return "redirect:/admin/history";
        }
        if (ids == null || ids.isEmpty()) {
            redirect.addFlashAttribute("errorMessage", "Select at least one record to delete.");
            return "redirect:/admin/history";
        }

        User admin = principal.getUser();
        try {
            String message = switch (section) {
                case "items" -> {
                    int deleted = itemService.deleteItemHistory(ids, admin);
                    yield deleted + " item record(s) and their related claims were deleted.";
                }
                case "claims" -> {
                    int deleted = claimService.deleteClaimHistory(ids, admin);
                    yield deleted + " claim record(s) were deleted.";
                }
                default -> throw new IllegalArgumentException("Unknown history section.");
            };
            redirect.addFlashAttribute("successMessage", message);
        } catch (IllegalArgumentException | IllegalStateException | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage",
                    "The records could not be deleted. Nothing was changed. Please try again.");
        }
        return "redirect:/admin/history#" + section + "-history";
    }

    private static void addIfPresent(RedirectAttributes redirect, String name, String value) {
        if (value != null && !value.isBlank()) {
            redirect.addAttribute(name, value);
        }
    }

    /** True when the date falls in the range; an empty bound means no limit. */
    private boolean inRange(LocalDate date, LocalDate from, LocalDate to) {
        return (from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to));
    }
}