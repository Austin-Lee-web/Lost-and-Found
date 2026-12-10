package com.sti.lostfound.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Friendly error pages: 403 (no permission), 404 (not found), and a general error page.
 * Spring sends every error to /error; access-denied sends the user to /access-denied.
 */
@Controller
public class ErrorPageController {

    /** Shows the right friendly message for the HTTP status code of the error. */
    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object code = request.getAttribute("jakarta.servlet.error.status_code");
        int status = code == null ? 500 : (Integer) code;
        model.addAttribute("status", status);
        if (status == 404) {
            model.addAttribute("title", "Page not found");
            model.addAttribute("message", "The page you asked for does not exist.");
        } else if (status == 403) {
            model.addAttribute("title", "Access denied");
            model.addAttribute("message", "You do not have permission to open this page.");
        } else {
            model.addAttribute("title", "Something went wrong");
            model.addAttribute("message", "Please go back and try again.");
        }
        return "error/page";
    }

    /** Shown when a logged-in user tries to open a page their role cannot use. */
    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("title", "Access denied");
        model.addAttribute("message", "You do not have permission to open this page.");
        return "error/page";
    }
}
