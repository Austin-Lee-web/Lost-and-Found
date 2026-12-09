package com.sti.lostandfound.controller;

import com.sti.lostandfound.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Turns unexpected errors into the friendly error page instead of a raw stack trace.
 * Business errors from forms are shown on the form itself; these handlers cover
 * the rest, such as a missing record or a blocked page.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    public ModelAndView notFound(Exception ex) {
        return errorView(HttpStatus.NOT_FOUND, "The page or record you asked for could not be found.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView forbidden(AccessDeniedException ex) {
        return errorView(HttpStatus.FORBIDDEN, "You do not have permission to open this page.");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView unexpected(Exception ex) {
        log.error("Unexpected error while handling a request", ex);
        return errorView(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
    }

    private ModelAndView errorView(HttpStatus status, String message) {
        ModelAndView view = new ModelAndView("error/error");
        view.setStatus(status);
        view.addObject("status", status.value());
        view.addObject("message", message);
        return view;
    }
}
