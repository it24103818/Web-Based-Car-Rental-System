package com.quick.carrentify.controller;

import com.quick.carrentify.dto.BookingDTO;
import com.quick.carrentify.dto.PaymentDTO;
import com.quick.carrentify.service.BookingService;
import com.quick.carrentify.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private BookingService bookingService;

    @GetMapping("/process")
    public String showProcessForm(Model model, @RequestParam(required = false) Long bookingId) {
        PaymentDTO payment = new PaymentDTO();
        if (bookingId != null) {
            BookingDTO booking = bookingService.getBookingById(bookingId);
            payment.setBookingId(bookingId);
            payment.setAmount(booking.getTotalCost());
        }
        model.addAttribute("payment", payment);
        return "payments/process";
    }

    @PostMapping("/process")
    public String processPayment(@Valid @ModelAttribute("payment") PaymentDTO paymentDTO, BindingResult result) {
        if (result.hasErrors()) {
            return "payments/process";
        }
        paymentService.processPayment(paymentDTO);
        return "redirect:/home"; // Changed to home as per customer flow
    }
}