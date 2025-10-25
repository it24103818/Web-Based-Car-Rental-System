package com.quick.carrentify.controller;

import com.quick.carrentify.dto.FeedbackDTO;
import com.quick.carrentify.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping("/submit")
    public String showFeedbackForm(Model model) {
        model.addAttribute("feedback", new FeedbackDTO());
        return "feedback/submit";
    }

    @PostMapping("/submit")
    public String submitFeedback(@Valid @ModelAttribute("feedback") FeedbackDTO feedbackDTO, BindingResult result) {
        if (result.hasErrors()) {
            return "feedback/submit";
        }
        feedbackService.submitFeedback(feedbackDTO);
        return "redirect:/customer/dashboard";
    }
}