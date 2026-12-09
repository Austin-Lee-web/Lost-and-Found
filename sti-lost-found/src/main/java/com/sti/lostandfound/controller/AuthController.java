package com.sti.lostandfound.controller;

import com.sti.lostandfound.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Sign-in page and the home address, which sends each user to their own dashboard. */
@Controller
public class AuthController {

    @GetMapping("/")
    public String home(@AuthenticationPrincipal CustomUserDetails principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        return "redirect:" + principal.getUser().getDashboardPath();
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
