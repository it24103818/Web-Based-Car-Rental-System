package com.quick.carrentify.controller;

import com.quick.carrentify.dto.IncidentDTO;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.service.IncidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/incidents")
public class IncidentController {

    @Autowired
    private IncidentService incidentService;

    @GetMapping("/list")
    public String listIncidents(Model model) {
        List<IncidentDTO> incidents = incidentService.getAllIncidents();
        model.addAttribute("incidents", incidents);
        return "incidents/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("incident", new IncidentDTO());
        return "incidents/create";
    }

    @PostMapping("/create")
    public String createIncident(@Valid @ModelAttribute("incident") IncidentDTO incidentDTO,
                                 BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "incidents/create";
        }
        try {
            incidentService.createIncident(incidentDTO);
            return "redirect:/incidents/list";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "incidents/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            IncidentDTO incident = incidentService.getIncidentById(id);
            model.addAttribute("incident", incident);
            return "incidents/edit";
        } catch (Exception e) {
            model.addAttribute("error", "Incident not found");
            return "redirect:/incidents/list";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateIncident(@PathVariable Long id,
                                 @Valid @ModelAttribute("incident") IncidentDTO incidentDTO,
                                 BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "incidents/edit";
        }
        try {
            incidentDTO.setId(id);
            incidentService.updateIncident(incidentDTO);
            return "redirect:/incidents/list";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "incidents/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteIncident(@PathVariable Long id) {
        try {
            incidentService.deleteIncident(id);
        } catch (Exception e) {
            // Log the exception or handle it (e.g., add to model or session)
        }
        return "redirect:/incidents/list";
    }

    @GetMapping("/view/{id}")
    public String viewIncident(@PathVariable Long id, Model model) {
        try {
            IncidentDTO incident = incidentService.getIncidentById(id);
            model.addAttribute("incident", incident);
            return "incidents/view";
        } catch (Exception e) {
            model.addAttribute("error", "Incident not found");
            return "redirect:/incidents/list";
        }
    }
}