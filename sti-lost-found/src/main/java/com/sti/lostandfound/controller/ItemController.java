package com.sti.lostandfound.controller;

import com.sti.lostandfound.dto.ClaimForm;
import com.sti.lostandfound.exception.DuplicateClaimException;
import com.sti.lostandfound.exception.InvalidStatusTransitionException;
import com.sti.lostandfound.exception.ResourceNotFoundException;
import com.sti.lostandfound.model.Claim;
import com.sti.lostandfound.model.ClaimStatus;
import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.ItemStatus;
import com.sti.lostandfound.model.Role;
import com.sti.lostandfound.model.Student;
import com.sti.lostandfound.model.User;
import com.sti.lostandfound.security.CustomUserDetails;
import com.sti.lostandfound.service.ClaimService;
import com.sti.lostandfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** Item details (for students and administrators), the claim form, and the owner's cancel action. */
@Controller
public class ItemController {

    private final ItemService itemService;
    private final ClaimService claimService;

    public ItemController(ItemService itemService, ClaimService claimService) {
        this.itemService = itemService;
        this.claimService = claimService;
    }

    @GetMapping("/items/{id}")
    public String details(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User viewer = principal.getUser();
        Item item = findItem(id);

        boolean isAdmin = viewer.getRole() == Role.ADMIN;
        boolean isReporter = item.getReporter().getId().equals(viewer.getId());
        List<Claim> viewerClaims = viewer instanceof Student student ? claimService.findByClaimant(student) : List.of();
        boolean hasApprovedClaim = viewerClaims.stream().anyMatch(claim ->
                claim.getItem().getId().equals(item.getId())
                        && (claim.getStatus() == ClaimStatus.APPROVED || claim.getStatus() == ClaimStatus.COMPLETED));
        boolean hasActiveClaim = viewerClaims.stream().anyMatch(claim ->
                claim.getItem().getId().equals(item.getId())
                        && (claim.getStatus() == ClaimStatus.PENDING || claim.getStatus() == ClaimStatus.APPROVED));

        String blockedReason = claimBlockedReason(item, viewer, isAdmin, isReporter, hasActiveClaim);
        boolean showContact = isAdmin || isReporter || hasApprovedClaim;
        // The owner can cancel their own report only while it is still LOST.
        boolean canCancel = isReporter && item.getStatus() == ItemStatus.LOST;

        model.addAttribute("item", item);
        model.addAttribute("showContact", showContact);
        model.addAttribute("reporterDisplayName", showContact
                ? item.getReporter().getFullName()
                : shortName(item.getReporter().getFullName()));
        model.addAttribute("isReporter", isReporter);
        model.addAttribute("canCancel", canCancel);
        model.addAttribute("canClaim", blockedReason == null);
        model.addAttribute("claimBlockedReason", blockedReason);
        return "student/item-details";
    }

    @GetMapping("/items/{id}/claim")
    public String claimForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Item item = findItem(id);
        if (!item.isClaimable()) {
            redirect.addFlashAttribute("errorMessage", unavailableReason(item));
            return "redirect:/items/" + id;
        }
        model.addAttribute("item", item);
        model.addAttribute("claimForm", new ClaimForm());
        return "student/claim-item";
    }

    @PostMapping("/items/{id}/claim")
    public String submitClaim(@PathVariable Long id,
                              @Valid @ModelAttribute("claimForm") ClaimForm form,
                              BindingResult binding,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              Model model,
                              RedirectAttributes redirect) {
        Item item = findItem(id);
        model.addAttribute("item", item);
        if (binding.hasErrors()) {
            return "student/claim-item";
        }
        try {
            claimService.submitClaim(id, (Student) principal.getUser(),
                    form.getOwnershipExplanation(), form.getVerificationDetails(), form.getAdditionalNotes());
            redirect.addFlashAttribute("successMessage",
                    "Your claim was submitted. An administrator will review it.");
            return "redirect:/student/my-claims";
        } catch (IllegalArgumentException | IllegalStateException | DuplicateClaimException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "student/claim-item";
        }
    }

    /** The owner cancels their own LOST report. The service checks the owner and the status again. */
    @PostMapping("/items/{id}/cancel")
    public String cancelReport(@PathVariable Long id,
                               @AuthenticationPrincipal CustomUserDetails principal,
                               RedirectAttributes redirect) {
        try {
            itemService.cancelReport(id, principal.getUser());
            redirect.addFlashAttribute("successMessage", "Your lost report was cancelled.");
        } catch (IllegalStateException | InvalidStatusTransitionException | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/items/" + id;
    }

    private Item findItem(Long id) {
        return itemService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("That item could not be found."));
    }

    /** Returns the reason a viewer cannot claim the item, or null when they can. */
    private String claimBlockedReason(Item item, User viewer, boolean isAdmin, boolean isReporter, boolean hasActiveClaim) {
        if (!item.isClaimable()) {
            return unavailableReason(item);
        }
        if (isAdmin) {
            return "Administrators review claims but do not submit them.";
        }
        if (isReporter) {
            return "You cannot claim an item you reported yourself.";
        }
        if (hasActiveClaim) {
            return "You already have an active claim for this item.";
        }
        return null;
    }

    /** Explains why an item cannot be claimed. A LOST item is the owner's own report, so it is never claimed. */
    private String unavailableReason(Item item) {
        if (item.getStatus() == ItemStatus.LOST) {
            return "This is a lost report from its owner. Only found items can be claimed.";
        }
        return "This item is no longer available for claiming.";
    }

    /** "Juan Dela Cruz" becomes "Juan D." so the reporter is not fully exposed. */
    private String shortName(String fullName) {
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length < 2) {
            return parts[0];
        }
        return parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
    }
}