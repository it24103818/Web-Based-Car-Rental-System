package com.quick.carrentify.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CustomerController {

    @GetMapping("/customer/login")
    public String customerLogin() {
        return "login-customer";
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard() {
        return "redirect:/home";
    }
}