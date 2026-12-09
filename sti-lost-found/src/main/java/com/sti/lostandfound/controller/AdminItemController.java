package com.sti.lostandfound.controller;

import com.sti.lostandfound.dto.ItemForm;
import com.sti.lostandfound.dto.ItemSearchCriteria;
import com.sti.lostandfound.exception.InvalidStatusTransitionException;
import com.sti.lostandfound.exception.ResourceNotFoundException;
import com.sti.lostandfound.model.Item;
import com.sti.lostandfound.model.ItemCategory;
import com.sti.lostandfound.model.ItemStatus;
import com.sti.lostandfound.security.CustomUserDetails;
import com.sti.lostandfound.service.FileStorageService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Manage Items page: search, add, edit, change status, and delete. */
@Controller
@RequestMapping("/admin/items")
public class AdminItemController {

    private final ItemService itemService;
    private final FileStorageService fileStorageService;

    public AdminItemController(ItemService itemService, FileStorageService fileStorageService) {
        this.itemService = itemService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) String status,
                       Model model) {
        ItemSearchCriteria criteria = SearchParams.itemCriteria(keyword, category, status, null, null, null);
        model.addAttribute("criteria", criteria);
        model.addAttribute("items", itemService.search(criteria));
        model.addAttribute("categories", ItemCategory.values());
        model.addAttribute("statuses", ItemStatus.values());
        return "admin/manage-items";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        showItemForm(model, new ItemForm(), false, null);
        return "admin/item-form";
    }

    /**
     * Admin-added items are saved as LOST. The admin can then change the status
     * in Manage Items, within the rules the Item class enforces.
     */
    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("itemForm") ItemForm form, BindingResult binding,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            showItemForm(model, form, false, null);
            return "admin/item-form";
        }
        try {
            fileStorageService.validate(form.getImageFile());
            Item item = itemService.reportItem(ItemStatus.LOST, form.getName(), form.getCategory(),
                    form.getDescription(), form.getOccurredDate(), form.getLocation(),
                    form.getIdentifyingFeatures(), form.getContactInfo(), principal.getUser());
            fileStorageService.store(form.getImageFile())
                    .ifPresent(storedName -> itemService.attachImage(item.getId(), storedName));
            redirect.addFlashAttribute("successMessage", "Item " + item.getItemCode() + " was added.");
            return "redirect:/admin/items";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            showItemForm(model, form, false, null);
            return "admin/item-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Item item = findItem(id);
        ItemForm form = new ItemForm();
        form.setName(item.getName());
        form.setCategory(item.getCategory());
        form.setDescription(item.getDescription());
        form.setOccurredDate(item.getOccurredDate());
        form.setLocation(item.getLocation());
        form.setIdentifyingFeatures(item.getIdentifyingFeatures());
        form.setContactInfo(item.getContactInfo());
        showItemForm(model, form, true, id);
        return "admin/item-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("itemForm") ItemForm form, BindingResult binding,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            showItemForm(model, form, true, id);
            return "admin/item-form";
        }
        try {
            fileStorageService.validate(form.getImageFile());
            itemService.updateItem(id, form.getName(), form.getCategory(), form.getDescription(),
                    form.getOccurredDate(), form.getLocation(), form.getIdentifyingFeatures(),
                    form.getContactInfo(), principal.getUser());
            fileStorageService.store(form.getImageFile())
                    .ifPresent(storedName -> itemService.attachImage(id, storedName));
            redirect.addFlashAttribute("successMessage", "Item was updated.");
            return "redirect:/admin/items";
        } catch (IllegalArgumentException | IllegalStateException | ResourceNotFoundException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            showItemForm(model, form, true, id);
            return "admin/item-form";
        }
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam ItemStatus status,
                               @AuthenticationPrincipal CustomUserDetails principal,
                               RedirectAttributes redirect) {
        try {
            itemService.changeStatus(id, status, principal.getUser());
            redirect.addFlashAttribute("successMessage", "Status was updated to " + status.name() + ".");
        } catch (InvalidStatusTransitionException | IllegalStateException | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/items";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         RedirectAttributes redirect) {
        try {
            itemService.deleteItem(id, principal.getUser());
            redirect.addFlashAttribute("successMessage", "Item was deleted.");
        } catch (IllegalStateException | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/items";
    }

    private void showItemForm(Model model, ItemForm form, boolean editing, Long id) {
        model.addAttribute("itemForm", form);
        model.addAttribute("categories", ItemCategory.values());
        model.addAttribute("editing", editing);
        model.addAttribute("itemId", id);
    }

    private Item findItem(Long id) {
        return itemService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("That item could not be found."));
    }
}
