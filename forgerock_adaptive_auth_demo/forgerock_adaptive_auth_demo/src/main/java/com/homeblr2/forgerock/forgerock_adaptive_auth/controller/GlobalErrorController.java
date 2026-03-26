package com.homeblr2.forgerock.forgerock_adaptive_auth.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class GlobalErrorController implements ErrorController {

    @GetMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        // Get error status
        Object status = request.getAttribute("jakarta.servlet.error.status_code");
        Object exception = request.getAttribute("jakarta.servlet.error.exception");
        Object message = request.getAttribute("jakarta.servlet.error.message");

        int statusCode = 0;
        if (status != null) {
            statusCode = Integer.parseInt(status.toString());
        }

        String errorMessage = "An unexpected error occurred";
        if (message != null) {
            errorMessage = message.toString();
        }

        if (exception != null) {
            errorMessage += " | " + exception.toString();
        }

        model.addAttribute("status", statusCode);
        model.addAttribute("message", errorMessage);
        model.addAttribute("timestamp", System.currentTimeMillis());

        return "error";
    }

    public String getErrorPath() {
        return "/error";
    }
}

