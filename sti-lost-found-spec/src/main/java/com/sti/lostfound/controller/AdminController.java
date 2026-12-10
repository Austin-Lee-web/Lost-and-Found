package com.sti.lostfound.controller;


import com.sti.lostfound.model.ClaimStatus;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.security.CustomUserDetails;
import com.sti.lostfound.service.ActivityLogService;
import com.sti.lostfound.service.AdminActionService;
import com.sti.lostfound.service.ClaimService;
import com.sti.lostfound.service.ItemService;
import com.sti.lostfound.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * WHAT THIS FILE DOES:
 * Pages for admins: the Admin Dashboard (summary numbers, the next claim in line, recent admin
 * actions with an Undo button) and the History and Records page (the audit log with a keyword and
 * a date range, and delete for checked lines).
 *
 * DITO PUMAPASOK: DSA - the next claim comes from the front of the Queue (first come, first served),
 * Undo pops the top of the Stack, the dashboard peeks at the top 5 Stack entries, and the History
 * results are an ArrayList. OOP - constructor injection of service interfaces (abstraction).
 */

/**
 * Pages for admins: dashboard (with Undo), and the History page.
 * The URL prefix /admin is limited to admins by SecurityConfig.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ItemService itemService;
    private final ClaimService claimService;
    private final UserService userService;
    private final AdminActionService actionService;
    private final ActivityLogService activityLog;

    /** Constructor injection: Spring provides the services. */
    public AdminController(ItemService itemService, ClaimService claimService, UserService userService,
                           AdminActionService actionService, ActivityLogService activityLog) {
        this.itemService = itemService;
        this.claimService = claimService;
        this.userService = userService;
        this.actionService = actionService;
        this.activityLog = activityLog;
    }

    /**
     * Admin dashboard: summary numbers, the next claim in the queue (first come, first served),
     * and the recent admin actions from the Stack, with the Undo button.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long pending = claimService.findAll().stream()
                .filter(claim -> claim.getStatus() == ClaimStatus.PENDING).count();
        model.addAttribute("pendingCount", pending);
        model.addAttribute("lostCount", itemService.search(null, null, ItemStatus.LOST).size());
        model.addAttribute("foundCount", itemService.search(null, null, ItemStatus.FOUND).size());
        model.addAttribute("userCount", userService.findAll().size());
        model.addAttribute("nextClaim", claimService.nextClaimToReview().orElse(null));
        model.addAttribute("recentActions", actionService.recentActions(5));
        model.addAttribute("pageTitle", "Admin Dashboard");
        return "admin/dashboard";
    }

    /** Undoes the newest admin action (the top of the Stack). */
    @PostMapping("/undo")
    public String undo(@AuthenticationPrincipal CustomUserDetails principal, RedirectAttributes redirect) {
        String done = actionService.undoLastAction(principal.getUser());
        redirect.addFlashAttribute("successMessage", "Undone: " + done);
        return "redirect:/admin/dashboard";
    }

    /** History and Records: the audit log, with a keyword and a date range. */
    @GetMapping("/history")
    public String history(@RequestParam(required = false) String keyword,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                          Model model) {
        model.addAttribute("entries", activityLog.search(keyword, from, to));
        model.addAttribute("keyword", keyword);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("pageTitle", "History and Records");
        return "admin/history";
    }

    /** Deletes the checked history lines. User accounts are never deleted here. */
    @PostMapping("/history/delete")
    public String deleteHistory(@RequestParam(name = "selected", required = false) List<Long> selected,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirect) {
        int count = activityLog.deleteSelected(selected == null ? List.of() : selected, principal.getUser());
        if (count > 0) {
            redirect.addFlashAttribute("successMessage", "Deleted " + count + " history record(s).");
        } else {
            redirect.addFlashAttribute("errorMessage", "Select at least one record to delete.");
        }
        return "redirect:/admin/history";
    }
}
