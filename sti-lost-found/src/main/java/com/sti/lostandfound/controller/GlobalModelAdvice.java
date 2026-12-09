package com.sti.lostandfound.controller;

import com.sti.lostandfound.model.Student;
import com.sti.lostandfound.model.User;
import com.sti.lostandfound.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds the signed-in user to every page, so the sidebar, top bar, and profile
 * sections can show the user's name, role, and student number.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("currentUser")
    public User currentUser(@AuthenticationPrincipal CustomUserDetails principal) {
        return principal == null ? null : principal.getUser();
    }

    @ModelAttribute("currentStudentNumber")
    public String currentStudentNumber(@AuthenticationPrincipal CustomUserDetails principal) {
        if (principal != null && principal.getUser() instanceof Student student) {
            return student.getStudentNumber();
        }
        return "-";
    }
}
