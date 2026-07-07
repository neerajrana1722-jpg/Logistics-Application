package com.logistics.app.web.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Catches Spring Boot's default whitelabel error dispatch (any uncaught status code)
 * and the explicit accessDeniedPage("/error/403") target from SecurityConfig,
 * routing both to themed templates instead of leaking a stack trace.
 */
@Controller
public class ErrorPageController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = status != null ? Integer.parseInt(status.toString()) : 500;

        if (statusCode == 404) {
            model.addAttribute("message", "The page you're looking for doesn't exist.");
            return "error/404";
        }
        if (statusCode == 403) {
            model.addAttribute("message", "You do not have permission to access this page.");
            return "error/403";
        }
        model.addAttribute("message", "Something went wrong. Please try again or contact support.");
        return "error/500";
    }

    @GetMapping("/error/403")
    public String forbidden(Model model) {
        model.addAttribute("message", "You do not have permission to access this page.");
        return "error/403";
    }
}
