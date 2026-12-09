package com.sti.lostandfound.controller;

import com.sti.lostandfound.dto.UserForm;
import com.sti.lostandfound.exception.ResourceNotFoundException;
import com.sti.lostandfound.model.Role;
import com.sti.lostandfound.model.Student;
import com.sti.lostandfound.model.User;
import com.sti.lostandfound.security.CustomUserDetails;
import com.sti.lostandfound.service.UserService;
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

/** User Management page: list, add, edit, activate or deactivate, and delete accounts. */
@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String role,
                       Model model) {
        Role selectedRole = SearchParams.role(role);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("selectedRole", selectedRole);
        model.addAttribute("roles", Role.values());
        model.addAttribute("users", userService.search(SearchParams.clean(keyword), selectedRole));
        return "admin/user-management";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        showUserForm(model, new UserForm(), false, null);
        return "admin/user-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("userForm") UserForm form, BindingResult binding,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         Model model, RedirectAttributes redirect) {
        if (form.getRole() == null) {
            binding.rejectValue("role", "required", "Choose a role.");
        }
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            binding.rejectValue("password", "required", "A temporary password is required.");
        }
        if (binding.hasErrors()) {
            showUserForm(model, form, false, null);
            return "admin/user-form";
        }
        try {
            User created = userService.createUser(form.getRole(), form.getFullName(), form.getEmail(),
                    form.getStudentNumber(), form.getPassword(), principal.getUser());
            redirect.addFlashAttribute("successMessage", "Account created for " + created.getFullName() + ".");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            showUserForm(model, form, false, null);
            return "admin/user-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        User user = findUser(id);
        UserForm form = new UserForm();
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setRole(user.getRole());
        form.setStudentNumber(user instanceof Student student ? student.getStudentNumber() : null);
        showUserForm(model, form, true, id);
        return "admin/user-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("userForm") UserForm form, BindingResult binding,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            showUserForm(model, form, true, id);
            return "admin/user-form";
        }
        try {
            userService.updateUser(id, form.getFullName(), form.getEmail(), form.getStudentNumber(), principal.getUser());
            redirect.addFlashAttribute("successMessage", "Account was updated.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException | IllegalStateException | ResourceNotFoundException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            showUserForm(model, form, true, id);
            return "admin/user-form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggleActive(@PathVariable Long id,
                               @AuthenticationPrincipal CustomUserDetails principal,
                               RedirectAttributes redirect) {
        try {
            User user = findUser(id);
            boolean makeActive = !user.isActive();
            userService.setActive(id, makeActive, principal.getUser());
            redirect.addFlashAttribute("successMessage",
                    makeActive ? "Account was activated." : "Account was deactivated.");
        } catch (IllegalArgumentException | IllegalStateException | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal CustomUserDetails principal,
                         RedirectAttributes redirect) {
        try {
            userService.deleteUser(id, principal.getUser());
            redirect.addFlashAttribute("successMessage", "Account was deleted.");
        } catch (IllegalArgumentException | IllegalStateException | ResourceNotFoundException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    private void showUserForm(Model model, UserForm form, boolean editing, Long id) {
        model.addAttribute("userForm", form);
        model.addAttribute("roles", Role.values());
        model.addAttribute("editing", editing);
        model.addAttribute("userId", id);
    }

    private User findUser(Long id) {
        return userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("That account could not be found."));
    }
}
