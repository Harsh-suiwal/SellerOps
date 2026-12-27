package com.sellerops.web;

import com.sellerops.common.BusinessException;
import com.sellerops.common.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Turns exceptions into one readable error page. Details go to the log, not to the user. */
@ControllerAdvice
public class ErrorAdvice {

    private static final Logger log = LoggerFactory.getLogger(ErrorAdvice.class);

    static String page(Model model, int status, String heading, String message) {
        model.addAttribute("status", status);
        model.addAttribute("heading", heading);
        model.addAttribute("message", message);
        return "error";
    }

    @ExceptionHandler({NotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String notFound(NotFoundException e, Model model) {
        return page(model, 404, "Not found", e.getMessage());
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class,
            MethodArgumentTypeMismatchException.class, HttpRequestMethodNotSupportedException.class,
            ServletRequestBindingException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String unknownPage(Model model) {
        return page(model, 404, "Page not found", "Check the address, or choose a page from the menu.");
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    String businessRule(BusinessException e, HttpServletRequest request, Model model) {
        model.addAttribute("backUrl", recordUrl(request));
        return page(model, 409, "This can't be done now", e.getMessage());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    String changedBySomeoneElse(HttpServletRequest request, Model model) {
        model.addAttribute("backUrl", recordUrl(request));
        return page(model, 409, "Someone changed this first", "Open the record again and repeat your change.");
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    String busy(PessimisticLockingFailureException e, HttpServletRequest request, Model model) {
        log.warn("Lock problem: {}", e.getMessage());
        model.addAttribute("backUrl", recordUrl(request));
        return page(model, 409, "The record is busy", "Nothing was changed. Please try again.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    String integrity(DataIntegrityViolationException e, HttpServletRequest request, Model model) {
        log.warn("Database rule refused a change: {}", e.getMessage());
        model.addAttribute("backUrl", recordUrl(request));
        return page(model, 409, "This can't be saved", "It clashes with a record that already exists.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    String forbidden(Model model) {
        return page(model, 403, "You can't open this page", "Your role doesn't have access to it.");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    String unexpected(Exception e, HttpServletRequest request, Model model) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), e);
        return page(model, 500, "Something went wrong", "The problem was logged. Please try again.");
    }

    /** An action such as POST /orders/5/ship belongs to the page /orders/5. */
    private static String recordUrl(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        int lastSlash = path.lastIndexOf('/');
        return "POST".equals(request.getMethod()) && lastSlash > 0 ? path.substring(0, lastSlash) : null;
    }
}
