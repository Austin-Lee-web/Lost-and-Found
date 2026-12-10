package com.sti.lostfound.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * WHAT THIS FILE DOES:
 * Shows the "Access denied" page when a logged-in user opens a page their role cannot use.
 * Spring Boot handles the /error URL itself (BasicErrorController), so this class must not map /error.
 *
 * DITO PUMAPASOK: OOP - the page data is passed through the Model object, so the template does not
 * hard-code any values. DSA - none in this file.
 */

/**
 * Shown when a logged-in user tries to open a page their role cannot use.
 * Spring Boot handles /error on its own (BasicErrorController), so this class
 * must not map /error again.
 */
@Controller
public class ErrorPageController {

    /** Shown when a logged-in user tries to open a page their role cannot use. */
    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("title", "Access denied");
        model.addAttribute("message", "You do not have permission to open this page.");
        return "error/page";
    }
}