package com.sti.lostfound.controller;

import com.sti.lostfound.model.MenuLink;
import com.sti.lostfound.model.User;
import com.sti.lostfound.security.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * WHAT THIS FILE DOES:
 * Adds three values to every page: the logged-in user, the sidebar menu, and the address of the
 * current page. The sidebar uses the current address to highlight the menu item of the page
 * the user is on, so the highlight survives refreshes and needs no JavaScript.
 *
 * DITO PUMAPASOK: OOP - polymorphism: getMenuLinks() gives a different menu for a student and an
 * admin. DSA - none in this file.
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

    /**
     * Makes "currentPath" available to every template, for example "/admin/manage".
     * The query string (such as ?tab=items) is not included, so Manage stays highlighted on every tab.
     */
    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
