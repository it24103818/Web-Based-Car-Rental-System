package com.quick.carrentify.controller;

import com.quick.carrentify.dto.UserDTO;
import com.quick.carrentify.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;

@Controller
public class RegistrationController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @GetMapping("/register-customer")
    public String showCustomerRegistrationForm(Model model) {
        model.addAttribute("user", new UserDTO());
        return "register-customer";
    }

    @PostMapping("/register-customer")
    public String registerCustomer(@Valid @ModelAttribute("user") UserDTO userDTO, BindingResult result) {
        if (result.hasErrors()) {
            return "register-customer";
        }
        userService.registerCustomer(userDTO);

        // Auto-login after registration
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userDTO.getUsername(), userDTO.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return "redirect:/home"; // Changed to /home
    }

    @GetMapping("/register-admin")
    public String showAdminRegistrationForm(Model model) {
        model.addAttribute("user", new UserDTO());
        model.addAttribute("roles", new String[]{"ADMIN", "RENTAL_AGENT", "FINANCE_MANAGER", "SYSTEM_ADMINISTRATOR", "MECHANIC", "FLEET_MANAGER"});
        return "register-admin";
    }

    @PostMapping("/register-admin")
    public String registerAdmin(@Valid @ModelAttribute("user") UserDTO userDTO, BindingResult result) {
        if (result.hasErrors()) {
            return "register-admin";
        }
        // Validate role is a staff role (not CUSTOMER)
        if ("CUSTOMER".equals(userDTO.getRole())) {
            result.rejectValue("role", "error.role", "Invalid role for admin registration");
            return "register-admin";
        }
        userService.createUser(userDTO);

        // Auto-login after registration
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userDTO.getUsername(), userDTO.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return "redirect:/admin/dashboard";
    }
}