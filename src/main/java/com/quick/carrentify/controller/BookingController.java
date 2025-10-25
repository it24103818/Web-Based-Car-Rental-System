package com.quick.carrentify.controller;

import com.quick.carrentify.dto.BookingDTO;
import com.quick.carrentify.dto.CarDTO;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.service.BookingService;
import com.quick.carrentify.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private static final Logger logger = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;

    @Autowired
    private CarService carService;

    @GetMapping("/list")
    public String listBookings(Model model) {
        try {
            model.addAttribute("bookings", bookingService.getBookingsByCurrentUser());
            return "bookings/list";
        } catch (Exception e) {
            logger.error("Failed to load bookings list", e);
            model.addAttribute("error", "Failed to load bookings: " + e.getMessage());
            return "bookings/list"; // Try to render with error message
        }
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("booking", new BookingDTO());
        model.addAttribute("availableCars", carService.getAvailableCars());
        return "bookings/create";
    }

    @PostMapping("/create")
    public String createBooking(@Valid @ModelAttribute("booking") BookingDTO bookingDTO, BindingResult result, Model model) {
        if (result.hasErrors()) {
            logger.warn("Validation errors in booking creation: {}", result.getAllErrors());
            model.addAttribute("availableCars", carService.getAvailableCars());
            return "bookings/create";
        }
        try {
            bookingService.createBooking(bookingDTO);
            logger.info("Booking created successfully, redirecting to list");
            return "redirect:/bookings/list";
        } catch (Exception e) {
            logger.error("Failed to create booking", e);
            model.addAttribute("error", "Failed to create booking: " + e.getMessage());
            model.addAttribute("availableCars", carService.getAvailableCars());
            return "bookings/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        logger.info("Attempting to load edit form for booking ID: {}", id);
        if (!bookingService.belongsToCurrentUser(id)) {
            logger.warn("User not authorized to edit booking ID: {}", id);
            model.addAttribute("error", "You are not authorized to edit this booking.");
            model.addAttribute("bookings", bookingService.getBookingsByCurrentUser());
            return "bookings/list";
        }
        try {
            BookingDTO booking = bookingService.getBookingById(id);
            model.addAttribute("booking", booking);
            model.addAttribute("availableCars", carService.getAvailableCars());
            if (booking.getCarId() != null) {
                CarDTO currentCar = carService.getCarById(booking.getCarId());
                model.addAttribute("currentCar", currentCar);
                model.addAttribute("pricePerDay", currentCar.getPricePerDay());
                logger.debug("Loaded current car ID: {} with pricePerDay: {} for booking ID: {}", currentCar.getId(), currentCar.getPricePerDay(), id);
            } else {
                logger.warn("No carId found for booking ID: {}", id);
            }
            return "bookings/edit";
        } catch (ResourceNotFoundException e) {
            logger.error("Booking not found for ID: {}", id, e);
            model.addAttribute("error", "Booking not found with ID: " + id);
            model.addAttribute("bookings", bookingService.getBookingsByCurrentUser());
            return "bookings/list";
        } catch (Exception e) {
            logger.error("Error loading edit form for booking ID: {}", id, e);
            model.addAttribute("error", "Failed to load edit form: " + e.getMessage());
            model.addAttribute("bookings", bookingService.getBookingsByCurrentUser());
            return "bookings/list";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateBooking(@PathVariable Long id, @Valid @ModelAttribute("booking") BookingDTO bookingDTO, BindingResult result, Model model) {
        if (!bookingService.belongsToCurrentUser(id)) {
            model.addAttribute("error", "You are not authorized to edit this booking.");
            model.addAttribute("bookings", bookingService.getBookingsByCurrentUser());
            return "bookings/list";
        }
        if (result.hasErrors()) {
            model.addAttribute("availableCars", carService.getAvailableCars());
            if (bookingDTO.getCarId() != null) {
                model.addAttribute("currentCar", carService.getCarById(bookingDTO.getCarId()));
            }
            logger.warn("Validation errors for booking ID: {} . Errors: {}", id, result.getAllErrors());
            return "bookings/edit";
        }
        BookingDTO existingBooking = bookingService.getBookingById(id);
        if (bookingDTO.getStatus() == null || bookingDTO.getStatus().isEmpty()) {
            bookingDTO.setStatus(existingBooking.getStatus());
        }
        bookingDTO.setId(id);
        try {
            logger.info("Attempting to update booking ID: {} with startDate: {} and endDate: {}", id, bookingDTO.getStartDate(), bookingDTO.getEndDate());
            bookingService.updateBooking(bookingDTO);
            return "redirect:/bookings/list";
        } catch (jakarta.validation.ConstraintViolationException e) {
            logger.error("Validation failed for booking ID: {}", id, e);
            model.addAttribute("error", "Validation failed: " + e.getMessage());
            model.addAttribute("availableCars", carService.getAvailableCars());
            if (bookingDTO.getCarId() != null) {
                model.addAttribute("currentCar", carService.getCarById(bookingDTO.getCarId()));
            }
            return "bookings/edit";
        } catch (Exception e) {
            logger.error("Failed to update booking ID: {}", id, e);
            model.addAttribute("error", "Failed to update booking: " + e.getMessage());
            model.addAttribute("availableCars", carService.getAvailableCars());
            if (bookingDTO.getCarId() != null) {
                model.addAttribute("currentCar", carService.getCarById(bookingDTO.getCarId()));
            }
            return "bookings/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteBooking(@PathVariable Long id, Model model) {
        if (!bookingService.belongsToCurrentUser(id)) {
            model.addAttribute("error", "You are not authorized to delete this booking.");
            model.addAttribute("bookings", bookingService.getBookingsByCurrentUser());
            return "bookings/list";
        }
        try {
            BookingDTO booking = bookingService.getBookingById(id);
            if (!booking.getStatus().equals("PENDING")) {
                model.addAttribute("error", "Only PENDING bookings can be deleted.");
                model.addAttribute("bookings", bookingService.getBookingsByCurrentUser());
                return "bookings/list";
            }
            bookingService.deleteBooking(id);
            return "redirect:/bookings/list";
        } catch (ResourceNotFoundException e) {
            model.addAttribute("error", "Booking not found.");
            model.addAttribute("bookings", bookingService.getBookingsByCurrentUser());
            return "bookings/list";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to delete booking: " + e.getMessage());
            model.addAttribute("bookings", bookingService.getBookingsByCurrentUser());
            return "bookings/list";
        }
    }
}