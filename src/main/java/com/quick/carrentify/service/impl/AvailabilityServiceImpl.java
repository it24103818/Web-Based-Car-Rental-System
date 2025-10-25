package com.quick.carrentify.service.impl;

import com.quick.carrentify.dto.AvailabilityDTO;
import com.quick.carrentify.entity.CarAvailability;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.repository.CarAvailabilityRepository;
import com.quick.carrentify.service.AvailabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AvailabilityServiceImpl implements AvailabilityService {

    private static final Logger logger = LoggerFactory.getLogger(AvailabilityServiceImpl.class);

    @Autowired
    private CarAvailabilityRepository carAvailabilityRepository;

    @Override
    public List<AvailabilityDTO> getAllAvailabilities() {
        return carAvailabilityRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AvailabilityDTO getAvailabilityById(Long id) {
        CarAvailability availability = carAvailabilityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Availability not found with id: " + id));
        return mapToDTO(availability);
    }

    @Override
    public void createAvailability(AvailabilityDTO availabilityDTO) {
        logger.info("Attempting to create availability for carId: {}", availabilityDTO.getCarId());
        validateAvailability(availabilityDTO, null);
        CarAvailability availability = mapToEntity(availabilityDTO);
        try {
            carAvailabilityRepository.save(availability);
            logger.info("Successfully created availability with id: {}", availability.getId());
        } catch (Exception e) {
            logger.error("Failed to save availability: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public void updateAvailability(AvailabilityDTO availabilityDTO) {
        if (availabilityDTO.getId() == null) {
            throw new IllegalArgumentException("Availability ID is required for update");
        }
        logger.info("Attempting to update availability with id: {}", availabilityDTO.getId());
        validateAvailability(availabilityDTO, availabilityDTO.getId());
        CarAvailability existingAvailability = carAvailabilityRepository.findById(availabilityDTO.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Availability not found with id: " + availabilityDTO.getId()));
        CarAvailability updatedAvailability = mapToEntity(availabilityDTO);
        updatedAvailability.setId(existingAvailability.getId());
        try {
            carAvailabilityRepository.save(updatedAvailability);
            logger.info("Successfully updated availability with id: {}", updatedAvailability.getId());
        } catch (Exception e) {
            logger.error("Failed to update availability: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public void deleteAvailability(Long id) {
        logger.info("Attempting to delete availability with id: {}", id);
        if (!carAvailabilityRepository.existsById(id)) {
            throw new ResourceNotFoundException("Availability not found with id: " + id);
        }
        try {
            carAvailabilityRepository.deleteById(id);
            logger.info("Successfully deleted availability with id: {}", id);
        } catch (Exception e) {
            logger.error("Failed to delete availability: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public boolean isCarAvailable(Long carId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return false;
        }

        LocalDate now = LocalDate.now(); // October 21, 2025
        if (startDate.isBefore(now)) {
            return false;
        }

        List<CarAvailability> overlapping = carAvailabilityRepository.findByCarIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                carId, startDate, endDate);
        return overlapping.stream()
                .noneMatch(a -> !a.getIsAvailable());
    }

    // Mapping methods
    private AvailabilityDTO mapToDTO(CarAvailability availability) {
        AvailabilityDTO dto = new AvailabilityDTO();
        dto.setId(availability.getId());
        dto.setCarId(availability.getCarId());
        dto.setStartDate(availability.getStartDate());
        dto.setEndDate(availability.getEndDate());
        dto.setIsAvailable(availability.getIsAvailable());
        return dto;
    }

    private CarAvailability mapToEntity(AvailabilityDTO dto) {
        CarAvailability availability = new CarAvailability();
        if (dto.getId() != null) { // Only set id for updates
            availability.setId(dto.getId());
        }
        availability.setCarId(dto.getCarId());
        availability.setStartDate(dto.getStartDate());
        availability.setEndDate(dto.getEndDate());
        availability.setIsAvailable(dto.getIsAvailable());
        return availability;
    }

    // Validation method
    private void validateAvailability(AvailabilityDTO availabilityDTO, Long existingId) {
        LocalDate now = LocalDate.now(); // October 21, 2025
        if (availabilityDTO.getStartDate() != null && availabilityDTO.getEndDate() != null) {
            if (availabilityDTO.getStartDate().isAfter(availabilityDTO.getEndDate())) {
                throw new IllegalArgumentException("Start date must be before end date");
            }
            if (availabilityDTO.getStartDate().isBefore(now)) {
                throw new IllegalArgumentException("Start date must be today or in the future");
            }

            List<CarAvailability> overlapping = carAvailabilityRepository.findByCarIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                    availabilityDTO.getCarId(), availabilityDTO.getStartDate(), availabilityDTO.getEndDate());
            if (!overlapping.isEmpty()) {
                boolean hasConflict = overlapping.stream()
                        .anyMatch(a -> !a.getId().equals(existingId) && !a.getIsAvailable());
                if (hasConflict) {
                    throw new IllegalArgumentException("The selected date range overlaps with an existing unavailable period for this car.");
                }
            }
        }
    }
}