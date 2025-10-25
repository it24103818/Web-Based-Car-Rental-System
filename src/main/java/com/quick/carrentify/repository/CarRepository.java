package com.quick.carrentify.repository;

import com.quick.carrentify.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Long> {
    List<Car> findByStatus(String status);


    Optional<Car> findByLicensePlate(String licensePlate);
}