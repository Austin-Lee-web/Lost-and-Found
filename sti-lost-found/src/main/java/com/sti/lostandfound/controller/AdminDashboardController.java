package com.sti.lostandfound.controller;

import com.sti.lostandfound.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Administrator home page: totals, recent reports, recent claims, and recent actions. */
@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        DashboardService.AdminStats stats = dashboardService.adminStats();
        long chartMax = Math.max(1L, Math.max(
                Math.max(stats.lostItems(), stats.foundItems()),
                Math.max(Math.max(stats.pendingClaims(), stats.approvedClaims()), stats.returnedItems())));

        model.addAttribute("stats", stats);
        model.addAttribute("chartMax", chartMax);
        model.addAttribute("recentItems", dashboardService.recentItems());
        model.addAttribute("recentClaims", dashboardService.recentClaims());
        model.addAttribute("recentActions", dashboardService.recentAdminActions());
        return "admin/dashboard";
    }
}
