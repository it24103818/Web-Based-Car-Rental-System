package com.quick.carrentify.service;

import com.quick.carrentify.dto.AvailabilityDTO;
import java.time.LocalDate;
import java.util.List;

public interface AvailabilityService {
    List<AvailabilityDTO> getAllAvailabilities();
    AvailabilityDTO getAvailabilityById(Long id);
    void createAvailability(AvailabilityDTO availabilityDTO);
    void updateAvailability(AvailabilityDTO availabilityDTO);
    void deleteAvailability(Long id);

    /**
     * Checks if a car is available for the given date range.
     * Returns true if no overlapping unavailable periods exist, false otherwise.
     *
     * @param carId     The ID of the car
     * @param startDate The start date of the booking
     * @param endDate   The end date of the booking
     * @return boolean indicating availability
     */
    boolean isCarAvailable(Long carId, LocalDate startDate, LocalDate endDate);
}