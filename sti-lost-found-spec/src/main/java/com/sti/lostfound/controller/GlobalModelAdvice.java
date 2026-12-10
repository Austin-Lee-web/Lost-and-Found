package com.sti.lostfound.controller;

import com.sti.lostfound.model.MenuLink;
import com.sti.lostfound.model.User;
import com.sti.lostfound.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * Adds two values to every page: the logged-in user and their sidebar menu.
 * OOP: Polymorphism - getMenuLinks() gives a different menu for a student and for an admin.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    /** Makes "currentUser" available to every template (null on the login and error pages). */
    @ModelAttribute("currentUser")
    public User currentUser(@AuthenticationPrincipal CustomUserDetails principal) {
        return principal == null ? null : principal.getUser();
    }

    /** Makes "menuLinks" available to every template, based on the user's role. */
    @ModelAttribute("menuLinks")
    public List<MenuLink> menuLinks(@AuthenticationPrincipal CustomUserDetails principal) {
        return principal == null ? List.of() : principal.getUser().getMenuLinks();
    }
}
