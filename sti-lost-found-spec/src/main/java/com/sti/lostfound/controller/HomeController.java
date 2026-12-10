package com.sti.lostfound.controller;

import com.sti.lostfound.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The root address "/". It sends each user to their own dashboard.
 */
@Controller
public class HomeController {

    /** Redirects to the dashboard that this user's class reports (polymorphism). */
    @GetMapping("/")
    public String home(@AuthenticationPrincipal CustomUserDetails principal) {
        return "redirect:" + principal.getUser().getDashboardUrl();
    }
}
