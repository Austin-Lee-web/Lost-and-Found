package com.sti.lostfound.controller;

import com.sti.lostfound.dto.ClaimForm;
import com.sti.lostfound.exception.ResourceNotFoundException;
import com.sti.lostfound.model.Claim;
import com.sti.lostfound.model.ClaimStatus;
import com.sti.lostfound.model.Item;
import com.sti.lostfound.model.ItemStatus;
import com.sti.lostfound.model.ReportType;
import com.sti.lostfound.model.Role;
import com.sti.lostfound.model.User;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * WHAT THIS FILE DOES:
 * Controller for the Item Details page (/items/{id}). It shows one item, lets a student submit
 * a claim from the form on the same page, and lets the owner cancel a LOST report.
 * It also decides which buttons and contact details each viewer is allowed to see.
 *
 * DITO PUMAPASOK: OOP - the claim is submitted as a User (the parent class), and the service checks
 * who may claim (polymorphism through the User parent class). DSA - the item lookup goes through the HashMap
 * inside ItemService.findById(), and the claim check loops through an ArrayList of claims.
 */

/**
 * Item Details page. The claim form is on the same page, so there is no separate claim page.
 * Students and admins both use this page; the buttons they see depend on their role.
 */
@Controller
public class ItemController {

    private final ItemService itemService;
    private final ClaimService claimService;
    private final FileStorageService fileStorage;

    /** Constructor injection: Spring provides the services. */
    public ItemController(ItemService itemService, ClaimService claimService, FileStorageService fileStorage) {
        this.itemService = itemService;
        this.claimService = claimService;
        this.fileStorage = fileStorage;
    }

    /** Shows one item. The HashMap lookup happens in ItemService.findById(). */
    @GetMapping("/items/{id}")
    public String details(@PathVariable Long id,
                          @AuthenticationPrincipal CustomUserDetails principal,
                          Model model) {
        Item item = findItem(id);
        renderDetails(item, principal.getUser(), model);
        return "item-details";
    }

    // CONNECTION FLOW:
    // Item Details page (claim form) -> ItemController.submitClaim (this method)
    //   -> ClaimService.submitClaim (interface, OOP abstraction)
    //   -> ClaimServiceImpl.submitClaim (checks duplicates, lost owner, secret mark)
    //   -> ClaimRepository.save (database)
    //   -> DataStructureManager.enqueueClaim -> PendingClaimQueue (Queue, added to the back)
    // The controller only passes the request on. It does not hold any rules itself.
    /**
     * A student submits a claim from the form on the Item Details page.
     * If a field is empty, the same page comes back with the messages next to the fields.
     */
    @PostMapping("/items/{id}/claim")
    public String submitClaim(@PathVariable Long id,
                              @Valid @ModelAttribute("claimForm") ClaimForm form,
                              BindingResult binding,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              Model model,
                              RedirectAttributes redirect) {
        Item item = findItem(id);
        if (binding.hasErrors()) {
            renderDetails(item, principal.getUser(), model);
            return "item-details";
        }
        try {
            // The service checks who may claim (the lost owner for linked found items, never the finder).
            User claimant = principal.getUser();
            String proofPhoto = fileStorage.storePrivate(form.getProofPhoto());   // private, null if none sent
            claimService.submitClaim(id, claimant, form.getOwnershipExplanation(), form.getProofDetails(),
                    form.getSecretMarkAnswer(), proofPhoto);
            redirect.addFlashAttribute("successMessage", "Your claim was submitted. An admin will review it.");
            return claimant.getRole() == Role.ADMIN ? "redirect:/admin/manage?tab=claims" : "redirect:/student/activity";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            renderDetails(item, principal.getUser(), model);
            return "item-details";
        }
    }

    /** The owner cancels their own LOST report. The service checks the owner and the status again. */
    @PostMapping("/items/{id}/cancel")
    public String cancelReport(@PathVariable Long id,
                               @AuthenticationPrincipal CustomUserDetails principal,
                               RedirectAttributes redirect) {
        itemService.cancelLostReport(id, principal.getUser());
        redirect.addFlashAttribute("successMessage", "Your lost report was cancelled.");
        return "redirect:/student/activity";
    }

    /** Finds the item or throws the 404 error. */
    private Item findItem(Long id) {
        return itemService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("That item could not be found."));
    }

    /**
     * Fills the model for the Item Details page. Decides what this viewer may see:
     * contact details (reporter, admin, or a student with an approved claim),
     * the Cancel button (owner of a LOST report), and the Claim form (when it is allowed).
     */
    private void renderDetails(Item item, User viewer, Model model) {
        boolean isAdmin = viewer.getRole() == Role.ADMIN;
        boolean isReporter = item.isReportedBy(viewer);
        boolean hasApproved = false;
        boolean hasActive = false;
        {   // every user, students and admins alike, can have claims (an admin can claim their own lost item)
            List<Claim> mine = claimService.claimsOf(viewer);
            for (Claim claim : mine) {
                if (!claim.getItem().getId().equals(item.getId())) {
                    continue;
                }
                if (claim.getStatus() == ClaimStatus.APPROVED || claim.getStatus() == ClaimStatus.COMPLETED) {
                    hasApproved = true;
                }
                if (claim.getStatus() == ClaimStatus.PENDING || claim.getStatus() == ClaimStatus.APPROVED) {
                    hasActive = true;
                }
            }
        }
        // A found report linked to a lost report can only be claimed by the owner of that lost report.
        boolean isLostOwner = item.getMatchedLost() != null && item.getMatchedLost().isReportedBy(viewer);
        String blockedReason = blockedReason(item, isAdmin, isReporter, isLostOwner, hasActive);
        model.addAttribute("item", item);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("isReporter", isReporter);
        model.addAttribute("showContact", isAdmin || isReporter || hasApproved);
        model.addAttribute("canCancel", isReporter && item.getStatus() == ItemStatus.LOST);
        model.addAttribute("canClaim", blockedReason == null);
        model.addAttribute("blockedReason", blockedReason);
        model.addAttribute("needsSecretMark", item.hasSecretMark());   // the form asks for the mark only then
        if (!model.containsAttribute("claimForm")) {
            model.addAttribute("claimForm", new ClaimForm());
        }
        // Lost report: list the FOUND reports matched with it, and the claims on them.
        // Only admins and the reporter see the finders' names and the claims.
        boolean isLost = item.getReportType() == ReportType.LOST;
        boolean showFinderTable = isAdmin || isReporter;
        List<Item> foundReports = isLost ? itemService.foundReportsOf(item) : List.of();
        List<Claim> claimsOnFinds = new ArrayList<>();
        if (isLost && showFinderTable) {
            for (Item found : foundReports) {
                claimsOnFinds.addAll(claimService.claimsOnItem(found));
            }
        }
        model.addAttribute("isLostReport", isLost);
        model.addAttribute("showFinderTable", showFinderTable);
        model.addAttribute("foundReports", foundReports);
        // "I Found This Item" only while nobody has reported finding it yet; students and admins can both report a find
        model.addAttribute("canFindIt", !isReporter && item.getStatus() == ItemStatus.LOST && foundReports.isEmpty());
        model.addAttribute("claimsOnFinds", claimsOnFinds);
        model.addAttribute("matchedLost", item.getMatchedLost());
        model.addAttribute("pageTitle", "Item Details");
    }

    /** Returns why the viewer cannot claim this item, or null if they can. */
    private String blockedReason(Item item, boolean isAdmin, boolean isReporter, boolean isLostOwner, boolean hasActive) {
        if (!item.isClaimable()) {
            return item.getStatus() == ItemStatus.LOST
                    ? "This is a lost report from its owner. Only found items can be claimed."
                    : "This item is no longer available for claiming.";
        }
        // Admins review claims, except an admin who lost the item may claim their own linked found item.
        if (isAdmin && !isLostOwner) {
            return "Administrators review claims but do not submit them.";
        }
        if (isReporter) {
            return "You cannot claim an item you reported yourself.";
        }
        // Real-life rule: the item goes back to the person who lost it, not to whoever asks first.
        if (item.getMatchedLost() != null && !isLostOwner) {
            return "This found item belongs to a lost report. Only the owner of that lost report can claim it.";
        }
        if (hasActive) {
            return "You already have an active claim for this item.";
        }
        return null;
    }
}
