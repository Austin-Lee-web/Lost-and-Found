package com.sti.lostfound.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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