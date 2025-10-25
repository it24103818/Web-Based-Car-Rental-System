package com.quick.carrentify.controller;

import com.quick.carrentify.dto.MaintenanceDTO;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.exception.ValidationException;
import com.quick.carrentify.service.CarService;
import com.quick.carrentify.service.MaintenanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/maintenance")
public class MaintenanceController {

    private static final Logger logger = LoggerFactory.getLogger(MaintenanceController.class);

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private CarService carService;

    @GetMapping("/list")
    public String listMaintenances(Model model) {
        try {
            model.addAttribute("maintenances", maintenanceService.getAllMaintenances());
            return "maintenance/list";
        } catch (Exception e) {
            logger.error("Error fetching maintenance records", e);
            model.addAttribute("error", "Failed to load maintenance records: " + e.getMessage());
            return "maintenance/list";
        }
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        try {
            MaintenanceDTO maintenance = new MaintenanceDTO();
            maintenance.setStatus(com.quick.carrentify.enums.MaintenanceStatus.PENDING);
            model.addAttribute("maintenance", maintenance);
            model.addAttribute("cars", carService.getAllCars());
            if (carService.getAllCars().isEmpty()) {
                logger.warn("No cars available for maintenance form");
                model.addAttribute("error", "No cars available. Please add a car first.");
            }
            return "maintenance/create";
        } catch (Exception e) {
            logger.error("Error loading create maintenance form", e);
            model.addAttribute("error", "Failed to load form: " + e.getMessage());
            return "maintenance/create";
        }
    }

    @PostMapping("/create")
    public String createMaintenance(@Valid @ModelAttribute("maintenance") MaintenanceDTO maintenanceDTO, BindingResult result, Model model) {
        if (result.hasErrors()) {
            logger.warn("Validation errors in create maintenance: {}", result.getAllErrors());
            model.addAttribute("cars", carService.getAllCars());
            return "maintenance/create";
        }
        try {
            logger.debug("Creating maintenance with data: {}", maintenanceDTO);
            // Additional validation for car_id
            if (!carService.getAllCars().stream().anyMatch(car -> car.getId().equals(maintenanceDTO.getCarId()))) {
                logger.error("Invalid car_id: {}", maintenanceDTO.getCarId());
                model.addAttribute("error", "Selected car does not exist.");
                model.addAttribute("cars", carService.getAllCars());
                return "maintenance/create";
            }
            maintenanceService.createMaintenance(maintenanceDTO);
            return "redirect:/maintenance/list";
        } catch (ValidationException | ResourceNotFoundException e) {
            logger.error("Error creating maintenance", e);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            return "maintenance/create";
        } catch (Exception e) {
            logger.error("Unexpected error creating maintenance", e);
            model.addAttribute("error", "Unexpected error: " + e.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            return "maintenance/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            MaintenanceDTO maintenance = maintenanceService.getMaintenanceById(id);
            model.addAttribute("maintenance", maintenance);
            model.addAttribute("cars", carService.getAllCars());
            if (carService.getAllCars().isEmpty()) {
                logger.warn("No cars available for maintenance edit form");
                model.addAttribute("error", "No cars available. Please add a car first.");
            }
            return "maintenance/edit";
        } catch (ResourceNotFoundException e) {
            logger.error("Maintenance not found: {}", id, e);
            model.addAttribute("error", e.getMessage());
            return "redirect:/maintenance/list";
        } catch (Exception e) {
            logger.error("Error loading edit maintenance form: {}", id, e);
            model.addAttribute("error", "Failed to load form: " + e.getMessage());
            return "redirect:/maintenance/list";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateMaintenance(@PathVariable Long id, @Valid @ModelAttribute("maintenance") MaintenanceDTO maintenanceDTO, BindingResult result, Model model) {
        if (result.hasErrors()) {
            logger.warn("Validation errors in update maintenance: {}", result.getAllErrors());
            model.addAttribute("cars", carService.getAllCars());
            return "maintenance/edit";
        }
        maintenanceDTO.setId(id);
        try {
            logger.debug("Updating maintenance with data: {}", maintenanceDTO);
            // Additional validation for car_id
            if (!carService.getAllCars().stream().anyMatch(car -> car.getId().equals(maintenanceDTO.getCarId()))) {
                logger.error("Invalid car_id: {}", maintenanceDTO.getCarId());
                model.addAttribute("error", "Selected car does not exist.");
                model.addAttribute("cars", carService.getAllCars());
                return "maintenance/edit";
            }
            maintenanceService.updateMaintenance(maintenanceDTO);
            return "redirect:/maintenance/list";
        } catch (ValidationException | ResourceNotFoundException e) {
            logger.error("Error updating maintenance: {}", id, e);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            return "maintenance/edit";
        } catch (Exception e) {
            logger.error("Unexpected error updating maintenance: {}", id, e);
            model.addAttribute("error", "Unexpected error: " + e.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            return "maintenance/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteMaintenance(@PathVariable Long id) {
        try {
            maintenanceService.deleteMaintenance(id);
            return "redirect:/maintenance/list";
        } catch (ResourceNotFoundException e) {
            logger.error("Maintenance not found for deletion: {}", id, e);
            return "redirect:/maintenance/list?error=" + e.getMessage();
        } catch (Exception e) {
            logger.error("Error deleting maintenance: {}", id, e);
            return "redirect:/maintenance/list?error=Unexpected error: " + e.getMessage();
        }
    }
}