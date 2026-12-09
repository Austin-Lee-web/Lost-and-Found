package com.sti.lostandfound.controller;

import com.sti.lostandfound.datastructure.DataStructureManager;
import com.sti.lostandfound.exception.InvalidStatusTransitionException;
import com.sti.lostandfound.exception.ResourceNotFoundException;
import com.sti.lostandfound.model.ClaimStatus;
import com.sti.lostandfound.security.CustomUserDetails;
import com.sti.lostandfound.service.ClaimService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Manage Claims page: review queue, approve, reject, reopen, and mark returned. */
@Controller
@RequestMapping("/admin/claims")
public class AdminClaimController {

    private final ClaimService claimService;
    private final DataStructureManager dataStructures;

    public AdminClaimController(ClaimService claimService, DataStructureManager dataStructures) {
        this.claimService = claimService;
        this.dataStructures = dataStructures;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status,
                       Model model) {
        ClaimStatus selected = SearchParams.claimStatus(status);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("selectedStatus", selected);
        model.addAttribute("claimStatuses", ClaimStatus.values());
        model.addAttribute("claims", claimService.search(SearchParams.clean(keyword), selected));
        model.addAttribute("queueSize", dataStructures.pendingClaimCount());
        model.addAttribute("nextClaim", claimService.peekNextPendingClaim().orElse(null));
        return "admin/manage-claims";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id,
                          @RequestParam(required = false) String adminNote,
                          @AuthenticationPrincipal CustomUserDetails principal,
                          RedirectAttributes redirect) {
        try {
            claimService.approveClaim(id, SearchParams.clean(adminNote), principal.getUser());
            redirect.addFlashAttribute("successMessage",
                    "Claim approved. Other pending claims for this item were rejected.");
        } catch (IllegalArgumentException | IllegalStateException | InvalidStatusTransitionException
                 | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/claims";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam(required = false) String adminNote,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         RedirectAttributes redirect) {
        try {
            claimService.rejectClaim(id, SearchParams.clean(adminNote), principal.getUser());
            redirect.addFlashAttribute("successMessage", "Claim rejected.");
        } catch (IllegalArgumentException | IllegalStateException | InvalidStatusTransitionException
                 | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/claims";
    }

    @PostMapping("/{id}/reopen")
    public String reopen(@PathVariable Long id,
                         @RequestParam(required = false) String adminNote,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         RedirectAttributes redirect) {
        try {
            claimService.reopenClaim(id, SearchParams.clean(adminNote), principal.getUser());
            redirect.addFlashAttribute("successMessage", "Claim reopened. It is back in the review queue.");
        } catch (IllegalArgumentException | IllegalStateException | InvalidStatusTransitionException
                 | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/claims";
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id,
                           @AuthenticationPrincipal CustomUserDetails principal,
                           RedirectAttributes redirect) {
        try {
            claimService.completeClaim(id, principal.getUser());
            redirect.addFlashAttribute("successMessage", "Claim completed. The item is marked as returned.");
        } catch (IllegalArgumentException | IllegalStateException | InvalidStatusTransitionException
                 | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/claims";
    }
}