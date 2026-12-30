package com.hospital.appointment_system.controller;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.ui.Model;

import org.springframework.stereotype.Controller;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home(Model model)
    {
        model.addAttribute("hospitalname", "Citycare Hospital");
        return "index";
    }
}
