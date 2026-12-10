package com.sti.lostfound.controller;

import com.sti.lostfound.exception.InvalidStatusTransitionException;
import com.sti.lostfound.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Catches errors from any controller, so the user never sees a crash page.
 * Business errors go back to the previous page with a message. A missing item shows the 404 page.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /** A page asked for something that does not exist: show the friendly 404 page. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public String notFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("title", "Not found");
        model.addAttribute("message", ex.getMessage());
        return "error/page";
    }

    /** A rule was broken (for example a bad status change): go back and show the message. */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class,
            InvalidStatusTransitionException.class})
    public String businessError(RuntimeException ex, HttpServletRequest request, RedirectAttributes redirect) {
        redirect.addFlashAttribute("errorMessage", ex.getMessage());
        String back = request.getHeader("Referer");
        return "redirect:" + (back == null ? "/" : back.replaceFirst("^https?://[^/]+", ""));
    }
}
