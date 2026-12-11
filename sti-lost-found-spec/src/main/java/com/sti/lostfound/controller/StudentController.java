package com.sti.lostfound.controller;

import com.sti.lostfound.dto.ItemForm;
import com.sti.lostfound.exception.ResourceNotFoundException;
import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemCategory;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.Role;
import com.sti.lostfound.model.Student;
import com.sti.lostfound.security.CustomUserDetails;
import com.sti.lostfound.service.ClaimService;
import com.sti.lostfound.service.FileStorageService;
import com.sti.lostfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * WHAT THIS FILE DOES:
 * Pages for students: the dashboard, Report an Item (LOST or FOUND, with a prefilled form when
 * a finder clicks "I Found This Item"), Browse Items with search and filters, and My Activity.
 *
 * DITO PUMAPASOK: OOP - inheritance (the logged-in User is cast to Student), method overloading
 * (ItemService.search(keyword) and search(keyword, category, status)), and abstraction (the
 * controller only talks to the service interfaces). DSA - Browse results come from the ArrayList
 * search, the fromItem prefill uses the HashMap lookup, and the dashboard uses a stream to take
 * only the newest 3 records.
 */

/**
 * Pages for students: dashboard, Report an Item, Browse Items, and My Activity.
 * The URL prefix /student is limited to students by SecurityConfig.
 */
@Controller
@RequestMapping("/student")
public class StudentController {

    private final ItemService itemService;
    private final ClaimService claimService;
    private final FileStorageService fileStorage;

    /** Constructor injection: Spring provides the services. */
    public StudentController(ItemService itemService, ClaimService claimService, FileStorageService fileStorage) {
        this.itemService = itemService;
        this.claimService = claimService;
        this.fileStorage = fileStorage;
    }

    /** Student dashboard: three summary numbers, recent reports and claims, and the big buttons. */
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        Student student = (Student) principal.getUser();
        List<Item> myReports = itemService.reportsOf(student);
        List<Claim> myClaims = claimService.claimsOf(student);
        model.addAttribute("reportCount", myReports.size());
        model.addAttribute("claimCount", myClaims.size());
        // Count only the found items that Browse Items actually lists (linked found reports are hidden there),
        // so the number matches what the student sees after clicking the card.
        model.addAttribute("availableCount", itemService.search(null, null, ItemStatus.FOUND).stream()
                .filter(i -> i.getMatchedLost() == null)
                .count());
        model.addAttribute("recentReports", myReports.stream().limit(3).toList());
        model.addAttribute("recentClaims", myClaims.stream().limit(3).toList());
        model.addAttribute("pageTitle", "Dashboard");
        return "student/dashboard";
    }

    /**
     * Shows the Report an Item form.
     * If fromItem is given (the finder clicked "I Found This Item"), the form is filled in
     * from that LOST item, so the finder only types the rest.
     */
    @GetMapping("/report")
    public String reportForm(@RequestParam(required = false) Long fromItem,
                             @RequestParam(required = false) ItemStatus type,
                             Model model) {
        ItemForm form = new ItemForm();
        if (fromItem != null) {
            Item lost = itemService.findById(fromItem)
                    .orElseThrow(() -> new ResourceNotFoundException("That item could not be found."));
            form.setType(ItemStatus.FOUND);                              // OOP: the finder reports a FOUND item
            form.setName(lost.getName());
            form.setCategory(lost.getCategory());
            form.setIdentifyingFeatures(lost.getIdentifyingFeatures());
            // The finder's own contact is NOT copied from the lost report: the owner's contact
            // must not be shown as the finder's, and the finder must be reachable by the owner.
            form.setLostItemId(lost.getId());   // the found report is linked to this LOST report
            model.addAttribute("fromItem", lost);
        } else {
            form.setType(type == null ? ItemStatus.LOST : type);
        }
        model.addAttribute("itemForm", form);
        model.addAttribute("categories", ItemCategory.values());
        model.addAttribute("pageTitle", "Report an Item");
        return "student/report";
    }

    /**
     * Saves a LOST or FOUND report. Bean Validation checks the form first; then the Item
     * rules and the photo rules are checked. Errors are shown on the same form.
     *
     * CONNECTION FLOW (Report an Item -> data structures):
     * 1. The photo is saved to disk by FileStorageService.
     * 2. ItemService.report() saves the row to the database and adds the item to the
     *    ArrayList and the HashMap in DataStructureManager.
     * 3. If the finder came from a LOST item, linkFoundReport() sets matchedLost on the
     *    new FOUND item and updates it in the data structures.
     * The "try" catches the rule errors (IllegalArgumentException, IllegalStateException)
     * so they can be shown on the form instead of crashing the page.
     */
    @PostMapping("/report")
    public String submitReport(@Valid @ModelAttribute("itemForm") ItemForm form, BindingResult binding,
                               @AuthenticationPrincipal CustomUserDetails principal,
                               Model model, RedirectAttributes redirect) {
        model.addAttribute("categories", ItemCategory.values());
        model.addAttribute("pageTitle", "Report an Item");
        if (binding.hasErrors()) {
            return "student/report";
        }
        try {
            String photo = fileStorage.store(form.getPhoto());
            Item saved = itemService.report(form.getType(), form.getName(), form.getCategory(),
                    form.getDescription(), form.getLocation(), form.getOccurredDate(),
                    form.getContactInfo(), form.getIdentifyingFeatures(), form.getCustodyLocation(),
                    photo, form.getSecretMark(), principal.getUser());
            if (form.getLostItemId() != null) {
                itemService.linkFoundReport(saved.getId(), form.getLostItemId(), principal.getUser());
            }
            redirect.addFlashAttribute("successMessage",
                    "Report saved. Your ticket number is " + saved.getTicketNumber() + ".");
            // Admins can report too, and they do not have the student pages, so send them to their dashboard.
            return principal.getUser().getRole() == Role.ADMIN ? "redirect:/admin/dashboard" : "redirect:/student/activity";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "student/report";
        }
    }

    /**
     * Browse Items with a search box and filters. With no filters, the simple keyword search is used;
     * with filters, the three-part search is used (method overloading in ItemService).
     */
    @GetMapping("/browse")
    public String browse(@RequestParam(required = false) String keyword,
                         @RequestParam(required = false) ItemCategory category,
                         @RequestParam(required = false) ItemStatus status,
                         Model model) {
        List<Item> items = (category == null && status == null)
                ? itemService.search(keyword)
                : itemService.search(keyword, category, status);
        // Linked found reports appear inside their lost report, and CLOSED items are never listed:
        // a closed item is finished and should not be offered to other students.
        List<Item> visible = items.stream()
                .filter(i -> i.getMatchedLost() == null)
                .filter(i -> i.getStatus() != ItemStatus.CLOSED)
                .toList();
        // One card per item: for each LOST card, look up its linked found report (if any) so the
        // card can show the whole journey in one strip: Lost, then Found, then Claimed.
        // HashMap (DSA): lets the card look up "which found item belongs to this lost item" by id.
        Map<Long, Item> foundByLost = new HashMap<>();
        for (Item lost : visible) {
            if (lost.isLostReport()) {
                itemService.foundReportsOf(lost).stream().findFirst()
                        .ifPresent(found -> foundByLost.put(lost.getId(), found));
            }
        }
        model.addAttribute("items", visible);
        model.addAttribute("foundByLost", foundByLost);
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("status", status);
        model.addAttribute("categories", ItemCategory.values());
        model.addAttribute("statuses", ItemStatus.values());
        model.addAttribute("pageTitle", "Browse Items");
        return "student/browse";
    }

    /** My Activity: two tables, my reports and my claims, with their current status. */
    @GetMapping("/activity")
    public String activity(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        Student student = (Student) principal.getUser();
        model.addAttribute("reports", itemService.reportsOf(student));
        model.addAttribute("claims", claimService.claimsOf(student));
        model.addAttribute("pageTitle", "My Activity");
        return "student/activity";
    }
}
