package com.sti.lostfound.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Shows the login page. Spring Security handles the actual login check (POST /login).
 */
@Controller
public class LoginController {

    /** Shows the login page with the demo accounts listed. */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
