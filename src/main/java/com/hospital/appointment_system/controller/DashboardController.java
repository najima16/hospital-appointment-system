package com.hospital.appointment_system.controller;



import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hospital.appointment_system.entity.User;
import com.hospital.appointment_system.service.UserService;

@Controller
public class DashboardController {

    private final UserService userService;

    public DashboardController(UserService userService) {
        this.userService = userService;
    }

    // After login, send each user to the dashboard for their role
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        User user = userService.getByEmail(authentication.getName());
        return switch (user.getRole()) {
            case ADMIN -> "redirect:/admin/dashboard";
            case DOCTOR -> "redirect:/doctor/dashboard";
            case PATIENT -> "redirect:/patient/dashboard";
        };
    }

    @GetMapping({"/admin/dashboard", "/doctor/dashboard", "/patient/dashboard"})
    public String roleDashboard(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        model.addAttribute("name", user.getFullName());
        model.addAttribute("role", user.getRole().name());
        return "dashboard";
    }
}
