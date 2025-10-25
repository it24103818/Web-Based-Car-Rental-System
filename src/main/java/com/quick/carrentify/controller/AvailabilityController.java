package com.quick.carrentify.controller;

import com.quick.carrentify.dto.AvailabilityDTO;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.service.AvailabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/availability")
public class AvailabilityController {

    private static final Logger logger = LoggerFactory.getLogger(AvailabilityController.class);

    @Autowired
    private AvailabilityService availabilityService;

    @GetMapping("/list")
    public String listAvailability(Model model) {
        model.addAttribute("availabilities", availabilityService.getAllAvailabilities());
        return "availability/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("availability", new AvailabilityDTO());
        return "availability/create";
    }

    @PostMapping("/create")
    public String createAvailability(@Valid @ModelAttribute("availability") AvailabilityDTO availabilityDTO, BindingResult result, Model model) {
        if (result.hasErrors()) {
            logger.warn("Validation errors in create availability: {}", result.getAllErrors());
            return "availability/create";
        }
        try {
            availabilityService.createAvailability(availabilityDTO);
            return "redirect:/availability/list";
        } catch (Exception e) {
            logger.error("Failed to create availability: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to create availability: " + e.getMessage());
            return "availability/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            AvailabilityDTO availability = availabilityService.getAvailabilityById(id);
            model.addAttribute("availability", availability);
            return "availability/edit";
        } catch (ResourceNotFoundException e) {
            logger.error("Availability not found: {}", e.getMessage());
            model.addAttribute("error", "Availability not found.");
            model.addAttribute("availabilities", availabilityService.getAllAvailabilities());
            return "availability/list";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateAvailability(@PathVariable Long id, @Valid @ModelAttribute("availability") AvailabilityDTO availabilityDTO, BindingResult result, Model model) {
        if (result.hasErrors()) {
            logger.warn("Validation errors in update availability: {}", result.getAllErrors());
            return "availability/edit";
        }
        availabilityDTO.setId(id);
        try {
            availabilityService.updateAvailability(availabilityDTO);
            return "redirect:/availability/list";
        } catch (Exception e) {
            logger.error("Failed to update availability: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to update availability: " + e.getMessage());
            return "availability/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteAvailability(@PathVariable Long id, Model model) {
        try {
            availabilityService.deleteAvailability(id);
            return "redirect:/availability/list";
        } catch (ResourceNotFoundException e) {
            logger.error("Availability not found for deletion: {}", e.getMessage());
            model.addAttribute("error", "Availability not found.");
            model.addAttribute("availabilities", availabilityService.getAllAvailabilities());
            return "availability/list";
        } catch (Exception e) {
            logger.error("Failed to delete availability: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to delete availability: " + e.getMessage());
            model.addAttribute("availabilities", availabilityService.getAllAvailabilities());
            return "availability/list";
        }
    }
}