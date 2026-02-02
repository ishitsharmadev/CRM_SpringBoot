package com.crm.CRM.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginRedirectController {
    @GetMapping("/login")
    public String redirectToFrontendLogin() {
        // Redirect to frontend login page (adjust path if needed)
        return "redirect:/";
    }
}
