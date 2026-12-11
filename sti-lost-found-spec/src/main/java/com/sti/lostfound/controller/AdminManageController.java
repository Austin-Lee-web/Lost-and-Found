package com.sti.lostfound.controller;

import com.sti.lostfound.dto.UserForm;
import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.ClaimStatus;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.Role;
import com.sti.lostfound.security.CustomUserDetails;
import com.sti.lostfound.service.ClaimService;
import com.sti.lostfound.service.ItemService;
import com.sti.lostfound.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

/**
 * WHAT THIS FILE DOES:
 * Controller for the Manage page, which has three tabs: Items, Claims, and Users. It changes item
 * status, approves, rejects, or completes claims, and adds, edits, activates, or deletes accounts.
 * Each tab is a link (?tab=...), so no JavaScript is used.
 *
 * DITO PUMAPASOK: OOP - abstraction (the services are interfaces), encapsulation (the form is
 * checked with @Valid before it reaches the service), and inheritance (createAdmin and
 * createStudent both create a User subclass). DSA - the claim actions update the Queue and the
 * Stack inside the services, and the tables are lists (ArrayList) returned by the searches.
 */

/**
 * The Manage page with three tabs: Items, Claims, and Users.
 * Each tab is a link (?tab=items, ?tab=claims, ?tab=users), so no JavaScript is needed.
 */
@Controller
@RequestMapping("/admin")
public class AdminManageController {

    // Items the admin can set by hand. CLAIMED and RETURNED come from the claim process only.
    private static final List<ItemStatus> MANUAL_STATUSES = List.of(ItemStatus.LOST, ItemStatus.FOUND, ItemStatus.CLOSED);

    private final ItemService itemService;
    private final ClaimService claimService;
    private final UserService userService;

    /** Constructor injection: Spring provides the services. */
    public AdminManageController(ItemService itemService, ClaimService claimService, UserService userService) {
        this.itemService = itemService;
        this.claimService = claimService;
        this.userService = userService;
    }

    /** Shows the Manage page on the chosen tab. */
    @GetMapping("/manage")
    public String manage(@RequestParam(defaultValue = "items") String tab, Model model) {
        loadManage(tab, model);
        return "admin/manage";
    }

    /** Changes an item's status (only the manual statuses are offered). */
    @PostMapping("/items/{id}/status")
    public String changeItemStatus(@PathVariable Long id, @RequestParam ItemStatus status,
                                   @AuthenticationPrincipal CustomUserDetails principal,
                                   RedirectAttributes redirect) {
        itemService.changeStatus(id, status, principal.getUser());
        redirect.addFlashAttribute("successMessage", "Item status updated to " + status + ".");
        return "redirect:/admin/manage?tab=items";
    }

    /** Deletes an item. A LOST report also deletes its linked FOUND reports and their claims. */
    @PostMapping("/items/{id}/delete")
    public String deleteItem(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                             RedirectAttributes redirect) {
        itemService.deleteItem(id, principal.getUser());
        redirect.addFlashAttribute("successMessage", "Item deleted.");
        return "redirect:/admin/manage?tab=items";
    }

    // CONNECTION FLOW:
    // Manage page, "Approve" button -> AdminManageController.approve (this method)
    //   -> ClaimServiceImpl.approveClaim: Claim.approve() and Item.changeStatus(CLAIMED) check the
    //      state machines, rival claims are rejected, the claim is removed from the Queue
    //      (PendingClaimQueue.remove), and an undo step is pushed on the Stack (recordAction).
    /** Approves a claim. The item becomes CLAIMED and the other pending claims are rejected. */
    @PostMapping("/claims/{id}/approve")
    public String approve(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                          RedirectAttributes redirect) {
        claimService.approveClaim(id, principal.getUser());
        redirect.addFlashAttribute("successMessage", "Claim approved. Other pending claims for this item were rejected.");
        return "redirect:/admin/manage?tab=claims";
    }

    /** Rejects a claim with the reason typed by the admin. */
    @PostMapping("/claims/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam String reason,
                         @AuthenticationPrincipal CustomUserDetails principal, RedirectAttributes redirect) {
        claimService.rejectClaim(id, reason, principal.getUser());
        redirect.addFlashAttribute("successMessage", "Claim rejected.");
        return "redirect:/admin/manage?tab=claims";
    }

    /** Marks an approved claim as completed after the item is handed over. */
    @PostMapping("/claims/{id}/complete")
    public String complete(@PathVariable Long id, @RequestParam String pickupCode,
                           @AuthenticationPrincipal CustomUserDetails principal,
                           RedirectAttributes redirect) {
        try {
            claimService.completeClaim(id, pickupCode, principal.getUser());
            redirect.addFlashAttribute("successMessage", "Claim completed. The item is marked as returned.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/manage?tab=claims";
    }

    /**
     * Adds a student or admin account. Field errors are shown next to each field on the same tab.
     */
    @PostMapping("/users")
    public String createUser(@Valid @ModelAttribute("userForm") UserForm form, BindingResult binding,
                             @AuthenticationPrincipal CustomUserDetails principal,
                             Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            loadManage("users", model);
            return "admin/manage";
        }
        try {
            if (form.getRole() == Role.ADMIN) {
                userService.createAdmin(form.getFullName(), form.getEmail(), form.getPassword(), principal.getUser());
            } else {
                userService.createStudent(form.getFullName(), form.getEmail(), form.getPassword(),
                        form.getStudentNumber(), principal.getUser());
            }
            redirect.addFlashAttribute("successMessage", "Account created.");
            return "redirect:/admin/manage?tab=users";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            loadManage("users", model);
            return "admin/manage";
        }
    }

    /** Changes a user's name and email. */
    @PostMapping("/users/{id}/update")
    public String updateUser(@PathVariable Long id, @RequestParam String fullName, @RequestParam String email,
                             @AuthenticationPrincipal CustomUserDetails principal, RedirectAttributes redirect) {
        userService.updateProfile(id, fullName, email, principal.getUser());
        redirect.addFlashAttribute("successMessage", "Account updated.");
        return "redirect:/admin/manage?tab=users";
    }

    /** Activates or deactivates an account. */
    @PostMapping("/users/{id}/active")
    public String setActive(@PathVariable Long id, @RequestParam boolean active,
                            @AuthenticationPrincipal CustomUserDetails principal, RedirectAttributes redirect) {
        userService.setActive(id, active, principal.getUser());
        redirect.addFlashAttribute("successMessage", active ? "Account activated." : "Account deactivated.");
        return "redirect:/admin/manage?tab=users";
    }

    /** Deletes an account, only when it has no reports or claims. */
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                             RedirectAttributes redirect) {
        userService.deleteUser(id, principal.getUser());
        redirect.addFlashAttribute("successMessage", "Account deleted.");
        return "redirect:/admin/manage?tab=users";
    }

    /** Fills the model for one tab of the Manage page. */
    private void loadManage(String tab, Model model) {
        model.addAttribute("tab", tab);
        model.addAttribute("items", itemService.search(null, null, null));
        List<Claim> claims = claimService.findAll();   // newest first
        // The waiting line: PENDING claims, oldest first (FIFO). The first one is the "next in line".
        List<Claim> queue = claims.stream()
                .filter(c -> c.getStatus() == ClaimStatus.PENDING)
                .sorted(Comparator.comparing(Claim::getSubmittedAt))
                .toList();
        // Claims already decided (approved, completed, or rejected), newest first.
        List<Claim> reviewed = claims.stream()
                .filter(c -> c.getStatus() != ClaimStatus.PENDING)
                .toList();
        model.addAttribute("nextClaim", claimService.nextClaimToReview().orElse(null));   // DSA: Queue head
        model.addAttribute("queue", queue);
        model.addAttribute("reviewed", reviewed);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("manualStatuses", MANUAL_STATUSES);
        model.addAttribute("roles", Role.values());
        if (!model.containsAttribute("userForm")) {
            model.addAttribute("userForm", new UserForm());
        }
        model.addAttribute("pageTitle", "Manage");
    }
}
