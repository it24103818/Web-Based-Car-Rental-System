package com.quick.carrentify.service;

import com.quick.carrentify.dto.CarDTO;

import java.util.List;

public interface CarService {
    List<CarDTO> getAllCars();
    CarDTO getCarById(Long id);
    CarDTO createCar(CarDTO carDTO);
    CarDTO updateCar(CarDTO carDTO);
    void deleteCar(Long id);

    List<CarDTO> getAvailableCars();

    void updateCarStatus(Long id, String status);
}