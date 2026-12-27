package com.sellerops.web;

import com.sellerops.user.CurrentUser;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {

    private final CurrentUser currentUser;
    private final boolean demo;

    public HomeController(CurrentUser currentUser, @Value("${app.seed}") boolean demo) {
        this.currentUser = currentUser;
        this.demo = demo;
    }

    @GetMapping("/")
    String home() {
        return "redirect:" + currentUser.get().getRole().getHomePage();
    }

    @GetMapping("/login")
    String login(Model model) {
        model.addAttribute("demo", demo);
        return "login";
    }

    /** Spring Security forwards here when a role or the CSRF token is wrong. */
    @RequestMapping("/access-denied")
    String accessDenied(HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return ErrorAdvice.page(model, 403, "You can't open this page",
                "Your role doesn't have access to it, or your session has ended.");
    }
}
