package com.quick.carrentify.controller;

import com.quick.carrentify.dto.BookingDTO;
import com.quick.carrentify.dto.CarDTO;
import com.quick.carrentify.dto.UserDTO;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.exception.ValidationException;
import com.quick.carrentify.service.BookingService;
import com.quick.carrentify.service.CarService;
import com.quick.carrentify.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/admin/bookings")
public class AdminBookingController {

    private static final Logger logger = LoggerFactory.getLogger(AdminBookingController.class);

    @Autowired
    private BookingService bookingService;

    @Autowired
    private CarService carService;

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public String listAllBookings(Model model) {
        try {
            List<BookingDTO> bookings = bookingService.getAllBookings();
            model.addAttribute("bookings", bookings);
            return "admin/bookings/list";
        } catch (Exception e) {
            logger.error("Error fetching bookings", e);
            model.addAttribute("error", "Failed to load bookings: " + e.getMessage());
            return "admin/bookings/list";
        }
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        try {
            model.addAttribute("booking", new BookingDTO());
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/create";
        } catch (Exception e) {
            logger.error("Error loading create booking form", e);
            model.addAttribute("error", "Failed to load form: " + e.getMessage());
            return "admin/bookings/create";
        }
    }

    @PostMapping("/create")
    public String createBooking(@Valid @ModelAttribute("booking") BookingDTO bookingDTO, BindingResult result, Model model) {
        if (result.hasErrors()) {
            logger.warn("Validation errors in create booking: {}", result.getAllErrors());
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/create";
        }
        try {
            bookingService.createBooking(bookingDTO);
            return "redirect:/admin/bookings/list";
        } catch (ValidationException | ResourceNotFoundException ex) {
            logger.error("Error creating booking", ex);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/create";
        } catch (DataIntegrityViolationException ex) {
            logger.error("Data integrity violation in create booking", ex);
            model.addAttribute("error", "Data integrity violation: " + ex.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/create";
        } catch (Exception ex) {
            logger.error("Unexpected error creating booking", ex);
            model.addAttribute("error", "Unexpected error: " + ex.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            BookingDTO booking = bookingService.getBookingById(id);
            model.addAttribute("booking", booking);
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/edit";
        } catch (ResourceNotFoundException ex) {
            logger.error("Booking not found: {}", id, ex);
            model.addAttribute("error", ex.getMessage());
            return "admin/bookings/list";
        } catch (Exception ex) {
            logger.error("Error loading edit form for booking: {}", id, ex);
            model.addAttribute("error", "Failed to load form: " + ex.getMessage());
            return "admin/bookings/list";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateBooking(@PathVariable Long id, @Valid @ModelAttribute("booking") BookingDTO bookingDTO, BindingResult result, Model model) {
        if (result.hasErrors()) {
            logger.warn("Validation errors in update booking: {}", result.getAllErrors());
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/edit";
        }
        bookingDTO.setId(id);
        try {
            bookingService.updateBooking(bookingDTO);
            return "redirect:/admin/bookings/list";
        } catch (ValidationException | ResourceNotFoundException ex) {
            logger.error("Error updating booking: {}", id, ex);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/edit";
        } catch (DataIntegrityViolationException ex) {
            logger.error("Data integrity violation in update booking: {}", id, ex);
            model.addAttribute("error", "Data integrity violation: " + ex.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/edit";
        } catch (Exception ex) {
            logger.error("Unexpected error updating booking: {}", id, ex);
            model.addAttribute("error", "Unexpected error: " + ex.getMessage());
            model.addAttribute("cars", carService.getAllCars());
            model.addAttribute("users", userService.getAllUsers());
            return "admin/bookings/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteBooking(@PathVariable Long id) {
        try {
            bookingService.deleteBooking(id);
            return "redirect:/admin/bookings/list";
        } catch (ResourceNotFoundException ex) {
            logger.error("Booking not found for deletion: {}", id, ex);
            return "redirect:/admin/bookings/list?error=" + ex.getMessage();
        } catch (Exception ex) {
            logger.error("Error deleting booking: {}", id, ex);
            return "redirect:/admin/bookings/list?error=Unexpected error: " + ex.getMessage();
        }
    }

    @GetMapping("/confirm/{id}")
    public String confirmBooking(@PathVariable Long id, Model model) {
        try {
            BookingDTO booking = bookingService.getBookingById(id);
            if ("PENDING".equals(booking.getStatus())) {
                booking.setStatus("CONFIRMED");
                bookingService.updateBooking(booking);
                logger.info("Booking confirmed: {}", id);
            } else {
                logger.warn("Cannot confirm booking {}: status is {}", id, booking.getStatus());
                model.addAttribute("error", "Cannot confirm booking: status is " + booking.getStatus());
            }
            return "redirect:/admin/bookings/list";
        } catch (ResourceNotFoundException ex) {
            logger.error("Booking not found for confirmation: {}", id, ex);
            return "redirect:/admin/bookings/list?error=" + ex.getMessage();
        } catch (Exception ex) {
            logger.error("Error confirming booking: {}", id, ex);
            return "redirect:/admin/bookings/list?error=Unexpected error: " + ex.getMessage();
        }
    }
}