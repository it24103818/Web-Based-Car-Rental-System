package com.quick.carrentify.repository;

import com.quick.carrentify.entity.CarAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CarAvailabilityRepository extends JpaRepository<CarAvailability, Long> {
    /**
     * Finds all availability records for a car that overlap with the given date range.
     * A record overlaps if its startDate is <= the given endDate and its endDate is >= the given startDate.
     *
     * @param carId     The ID of the car
     * @param startDate The start date of the range to check
     * @param endDate   The end date of the range to check
     * @return List of overlapping CarAvailability records
     */
    List<CarAvailability> findByCarIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long carId, LocalDate startDate, LocalDate endDate);
}