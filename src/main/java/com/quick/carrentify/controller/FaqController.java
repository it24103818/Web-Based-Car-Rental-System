package com.quick.carrentify.controller;

import com.quick.carrentify.dto.FaqDTO;
import com.quick.carrentify.service.FaqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class FaqController {

    @Autowired
    private FaqService faqService;

    @GetMapping("/faq")
    public String faq(Model model) {
        List<FaqDTO> faqs = faqService.getAllFaqs();
        model.addAttribute("faqs", faqs);
        return "faq";
    }
}