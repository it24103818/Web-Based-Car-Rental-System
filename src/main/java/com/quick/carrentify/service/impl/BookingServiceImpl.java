// src/main/java/com/quick.carrentify.service.impl/BookingServiceImpl.java
package com.quick.carrentify.service.impl;

import com.quick.carrentify.config.CustomUserDetails;
import com.quick.carrentify.dto.BookingDTO;
import com.quick.carrentify.dto.CarDTO;
import com.quick.carrentify.entity.Booking;
import com.quick.carrentify.entity.Car;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.exception.ValidationException;
import com.quick.carrentify.repository.BookingRepository;
import com.quick.carrentify.repository.CarRepository;
import com.quick.carrentify.service.AvailabilityService;
import com.quick.carrentify.service.BookingService;
import com.quick.carrentify.util.BookingSubject;
import com.quick.carrentify.util.UserObserver;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService, BookingSubject {

    private static final Logger logger = LoggerFactory.getLogger(BookingServiceImpl.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private AvailabilityService availabilityService;

    private final ModelMapper modelMapper;

    @Autowired
    public BookingServiceImpl(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.modelMapper.addMappings(new PropertyMap<BookingDTO, Booking>() {
            @Override
            protected void configure() {
                map().setCarId(source.getCarId());
            }
        });
    }

    private List<UserObserver> observers = new ArrayList<>();

    @Override
    public void addObserver(UserObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(UserObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Long userId, String message) {
        for (UserObserver observer : observers) {
            observer.update(userId, message);
        }
    }

    @Override
    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToDTOWithCar)
                .collect(Collectors.toList());
    }

    @Override
    public BookingDTO getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id));
        return mapToDTOWithCar(booking);
    }

    @Override
    @Transactional
    public BookingDTO createBooking(BookingDTO bookingDTO) {
        validateBookingDates(bookingDTO);
        Car car = carRepository.findById(bookingDTO.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Car", "id", bookingDTO.getCarId()));
        if (!availabilityService.isCarAvailable(bookingDTO.getCarId(), bookingDTO.getStartDate(), bookingDTO.getEndDate())) {
            throw new ValidationException("Car is not available for the selected dates due to maintenance or unavailability");
        }
        if (hasOverlappingBooking(bookingDTO.getCarId(), bookingDTO.getStartDate(), bookingDTO.getEndDate(), null)) {
            throw new ValidationException("Car is already booked for the selected dates");
        }
        long days = ChronoUnit.DAYS.between(bookingDTO.getStartDate(), bookingDTO.getEndDate()) + 1;
        bookingDTO.setTotalCost(days * car.getPricePerDay());
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new ValidationException("User not authenticated or ID not available");
        }
        bookingDTO.setUserId(userId);
        bookingDTO.setStatus("PENDING");
        Booking booking = modelMapper.map(bookingDTO, Booking.class);
        try {
            booking = bookingRepository.save(booking);
            logger.info("Booking saved successfully with ID: {}", booking.getId());
        } catch (Exception e) {
            logger.error("Failed to save booking: {}", e.getMessage(), e);
            throw new ValidationException("Failed to save booking: " + e.getMessage());
        }
        notifyObservers(booking.getUserId(), "Your booking has been created.");
        return mapToDTOWithCar(booking);
    }

    @Override
    @Transactional
    public BookingDTO updateBooking(BookingDTO bookingDTO) {
        logger.info("Attempting to update booking ID: {} with startDate: {} and endDate: {}", bookingDTO.getId(), bookingDTO.getStartDate(), bookingDTO.getEndDate());
        Booking existingBooking = bookingRepository.findById(bookingDTO.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingDTO.getId()));

        validateBookingDates(bookingDTO);
        Car car = carRepository.findById(bookingDTO.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Car", "id", bookingDTO.getCarId()));

        if (!availabilityService.isCarAvailable(bookingDTO.getCarId(), bookingDTO.getStartDate(), bookingDTO.getEndDate())) {
            throw new ValidationException("Car is not available for the selected dates due to maintenance or unavailability");
        }
        if (hasOverlappingBooking(bookingDTO.getCarId(), bookingDTO.getStartDate(), bookingDTO.getEndDate(), bookingDTO.getId())) {
            throw new ValidationException("Car is already booked for the selected dates");
        }

        long days = ChronoUnit.DAYS.between(bookingDTO.getStartDate(), bookingDTO.getEndDate()) + 1;
        double newTotalCost = days * car.getPricePerDay();
        bookingDTO.setTotalCost(newTotalCost);

        // Preserve immutable fields before mapping
        Long originalUserId = existingBooking.getUserId();
        String originalStatus = existingBooking.getStatus();  // If status shouldn't change, preserve it

        // Map updated fields
        modelMapper.map(bookingDTO, existingBooking);

        // Restore preserved fields to avoid overwriting with null
        existingBooking.setUserId(originalUserId);
        if (bookingDTO.getStatus() == null || bookingDTO.getStatus().isEmpty()) {
            existingBooking.setStatus(originalStatus);
        }

        try {
            existingBooking = bookingRepository.save(existingBooking);
            logger.info("Booking updated successfully with ID: {}", existingBooking.getId());
        } catch (Exception e) {
            logger.error("Failed to update booking with ID {}: {}", bookingDTO.getId(), e.getMessage(), e);
            throw new ValidationException("Failed to update booking: " + e.getMessage());
        }

        notifyObservers(existingBooking.getUserId(), "Your booking has been updated.");
        return mapToDTOWithCar(existingBooking);
    }

    @Override
    public void deleteBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id));
        bookingRepository.delete(booking);
        notifyObservers(booking.getUserId(), "Your booking has been deleted.");
    }

    @Override
    public List<BookingDTO> getBookingsByUserId(Long userId) {
        List<Booking> bookings = bookingRepository.findByUserId(userId);
        if (bookings == null) {
            return new ArrayList<>();
        }
        return bookings.stream()
                .map(this::mapToDTOWithCar)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDTO> getBookingsByCurrentUser() {
        Long currentUserId = getCurrentUserId();
        return getBookingsByUserId(currentUserId);
    }

    @Override
    public boolean belongsToCurrentUser(Long bookingId) {
        Long currentUserId = getCurrentUserId();
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));
        return booking.getUserId().equals(currentUserId);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == "anonymousUser") {
            logger.warn("Authentication failed: {}", (authentication == null ? "null" : authentication.getPrincipal()));
            throw new SecurityException("User not authenticated");
        }
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        if (userDetails == null || userDetails.getId() == null) {
            logger.warn("UserDetails or ID is null");
            throw new SecurityException("User ID not available");
        }
        return userDetails.getId();
    }

    private void validateBookingDates(BookingDTO bookingDTO) {
        if (bookingDTO.getStartDate() == null || bookingDTO.getEndDate() == null) {
            throw new ValidationException("Start date and end date are required");
        }
        if (bookingDTO.getEndDate().isBefore(bookingDTO.getStartDate())) {
            throw new ValidationException("End date must be after start date");
        }
        LocalDate today = LocalDate.now(); // 2025-10-21
        if (bookingDTO.getStartDate().isBefore(today)) {
            throw new ValidationException("Start date must be today or in the future");
        }
    }

    private boolean hasOverlappingBooking(Long carId, LocalDate startDate, LocalDate endDate, Long excludeBookingId) {
        List<Booking> overlapping = bookingRepository.findByCarIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(carId, endDate, startDate);
        return overlapping.stream()
                .filter(b -> excludeBookingId == null || !b.getId().equals(excludeBookingId))
                .anyMatch(b -> !"CANCELLED".equals(b.getStatus()));
    }

    private BookingDTO mapToDTOWithCar(Booking booking) {
        BookingDTO dto = modelMapper.map(booking, BookingDTO.class);
        Car car = carRepository.findById(booking.getCarId()).orElse(null);
        if (car != null) {
            dto.setCar(modelMapper.map(car, CarDTO.class));
        }
        return dto;
    }
}