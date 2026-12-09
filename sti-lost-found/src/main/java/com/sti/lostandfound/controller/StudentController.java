package com.sti.lostandfound.controller;

import com.sti.lostandfound.dto.ItemForm;
import com.sti.lostandfound.dto.ItemSearchCriteria;
import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.ItemCategory;
import com.sti.lostandfound.model.ItemStatus;
import com.sti.lostandfound.model.Student;
import com.sti.lostandfound.security.CustomUserDetails;
import com.sti.lostandfound.service.ClaimService;
import com.sti.lostandfound.service.DashboardService;
import com.sti.lostandfound.service.FileStorageService;
import com.sti.lostandfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** Pages for signed-in students: dashboard, reporting, browsing, and their own lists. */
@Controller
@RequestMapping("/student")
public class StudentController {

    private final ItemService itemService;
    private final ClaimService claimService;
    private final DashboardService dashboardService;
    private final FileStorageService fileStorageService;

    public StudentController(ItemService itemService, ClaimService claimService,
                             DashboardService dashboardService, FileStorageService fileStorageService) {
        this.itemService = itemService;
        this.claimService = claimService;
        this.dashboardService = dashboardService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails principal,
                            Model model) {
        Student student = studentOf(principal);
        model.addAttribute("stats", dashboardService.studentStats(student));
        model.addAttribute("recentItems", itemService.findReportsBy(student).stream().limit(5).toList());
        model.addAttribute("myClaims", claimService.findByClaimant(student));
        return "student/dashboard";
    }

    @GetMapping("/report-lost")
    public String reportLostForm(Model model) {
        prepareReportForm(model, new ItemForm());
        return "student/report-lost";
    }

    @PostMapping("/report-lost")
    public String reportLost(@Valid @ModelAttribute("itemForm") ItemForm form, BindingResult binding,
                             @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails principal,
                             Model model, RedirectAttributes redirect) {
        return saveReport(ItemStatus.LOST, "student/report-lost", "/student/my-reports",
                "Your lost item report was saved.", form, binding, principal, model, redirect);
    }

    @GetMapping("/report-found")
    public String reportFoundForm(Model model) {
        prepareReportForm(model, new ItemForm());
        return "student/report-found";
    }

    @PostMapping("/report-found")
    public String reportFound(@Valid @ModelAttribute("itemForm") ItemForm form, BindingResult binding,
                              @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails principal,
                              Model model, RedirectAttributes redirect) {
        return saveReport(ItemStatus.FOUND, "student/report-found", "/student/my-reports",
                "Your found item report was saved.", form, binding, principal, model, redirect);
    }

    @GetMapping("/browse")
    public String browse(@RequestParam(required = false) String keyword,
                         @RequestParam(required = false) String category,
                         @RequestParam(required = false) String status,
                         @RequestParam(required = false) String fromDate,
                         @RequestParam(required = false) String toDate,
                         @RequestParam(required = false) String location,
                         Model model) {
        ItemSearchCriteria criteria = com.sti.lostandfound.controller.SearchParams.itemCriteria(
                keyword, category, status, fromDate, toDate, location);
        model.addAttribute("criteria", criteria);
        model.addAttribute("items", itemService.search(criteria));
        model.addAttribute("categories", ItemCategory.values());
        model.addAttribute("statuses", List.of(ItemStatus.LOST, ItemStatus.FOUND));
        return "student/browse-items";
    }

    @GetMapping("/my-claims")
    public String myClaims(@org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails principal,
                           Model model) {
        model.addAttribute("claims", claimService.findByClaimant(studentOf(principal)));
        return "student/my-claims";
    }

    @GetMapping("/my-reports")
    public String myReports(@org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails principal,
                            Model model) {
        model.addAttribute("reports", itemService.findReportsBy(studentOf(principal)));
        return "student/my-reports";
    }

    private String saveReport(ItemStatus type, String view, String successRedirect, String successText,
                              ItemForm form, BindingResult binding, CustomUserDetails principal,
                              Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("categories", ItemCategory.values());
            return view;
        }
        try {
            fileStorageService.validate(form.getImageFile());
            Item item = itemService.reportItem(type, form.getName(), form.getCategory(), form.getDescription(),
                    form.getOccurredDate(), form.getLocation(), form.getIdentifyingFeatures(),
                    form.getContactInfo(), principal.getUser());
            fileStorageService.store(form.getImageFile())
                    .ifPresent(storedName -> itemService.attachImage(item.getId(), storedName));
            redirect.addFlashAttribute("successMessage", successText);
            return "redirect:" + successRedirect;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", ItemCategory.values());
            return view;
        }
    }

    private void prepareReportForm(Model model, ItemForm form) {
        model.addAttribute("itemForm", form);
        model.addAttribute("categories", ItemCategory.values());
    }

    private Student studentOf(CustomUserDetails principal) {
        return (Student) principal.getUser();
    }
}
