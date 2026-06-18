package com.cs202.foodordering.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Replaces Spring Boot's default "Whitelabel Error Page" with a proper template.
 * Spec: "The application must handle errors and exceptions properly."
 */
@Controller
public class GlobalErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute("jakarta.servlet.error.status_code");
        Object message = request.getAttribute("jakarta.servlet.error.message");

        model.addAttribute("status", status != null ? status.toString() : "Unknown");
        model.addAttribute("message",
            (message != null && !message.toString().isBlank())
                ? message.toString()
                : "An unexpected error occurred.");
        return "error";
    }
}
