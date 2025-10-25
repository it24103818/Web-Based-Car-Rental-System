package com.quick.carrentify.service.impl;

import com.quick.carrentify.dto.CarDTO;
import com.quick.carrentify.entity.Car;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.exception.ValidationException;
import com.quick.carrentify.repository.CarRepository;
import com.quick.carrentify.service.CarService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarServiceImpl implements CarService {

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CarDTO> getAllCars() {
        return carRepository.findAll().stream()
                .map(car -> modelMapper.map(car, CarDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CarDTO getCarById(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car", "id", id));
        return modelMapper.map(car, CarDTO.class);
    }

    @Override
    @Transactional
    public CarDTO createCar(CarDTO carDTO) {
        if (carRepository.findByLicensePlate(carDTO.getLicensePlate()).isPresent()) {
            throw new ValidationException("License plate already exists");
        }

        Car car = modelMapper.map(carDTO, Car.class);
        car.setStatus("AVAILABLE");
        car = carRepository.save(car);
        return modelMapper.map(car, CarDTO.class);
    }

    @Override
    @Transactional
    public CarDTO updateCar(CarDTO carDTO) {
        System.out.println("=== UPDATE CAR SERVICE DEBUG ===");
        System.out.println("ID: " + carDTO.getId());
        System.out.println("Brand: " + carDTO.getBrand());
        System.out.println("Model: " + carDTO.getModel());
        System.out.println("License Plate: " + carDTO.getLicensePlate());
        System.out.println("Price: $" + carDTO.getPricePerDay());

        Car existingCar = carRepository.findById(carDTO.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Car", "id", carDTO.getId()));


        existingCar.setBrand(carDTO.getBrand());
        existingCar.setModel(carDTO.getModel());
        existingCar.setYear(carDTO.getYear());
        existingCar.setLicensePlate(carDTO.getLicensePlate());
        existingCar.setColor(carDTO.getColor());
        existingCar.setPricePerDay(carDTO.getPricePerDay());
        existingCar.setStatus(carDTO.getStatus());


        if (!existingCar.getLicensePlate().equals(carDTO.getLicensePlate()) &&
                carRepository.findByLicensePlate(carDTO.getLicensePlate()).isPresent()) {
            throw new ValidationException("License plate already exists");
        }

        existingCar = carRepository.save(existingCar);

        System.out.println("✅ UPDATED Car ID: " + existingCar.getId());
        System.out.println("New Status: " + existingCar.getStatus());

        return modelMapper.map(existingCar, CarDTO.class);
    }

    @Override
    @Transactional
    public void deleteCar(Long id) {
        if (!carRepository.existsById(id)) {
            throw new ResourceNotFoundException("Car", "id", id);
        }
        carRepository.deleteById(id);
        System.out.println("✅ DELETED Car ID: " + id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDTO> getAvailableCars() {
        return carRepository.findByStatus("AVAILABLE").stream()
                .map(car -> modelMapper.map(car, CarDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateCarStatus(Long id, String status) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car", "id", id));
        car.setStatus(status);
        carRepository.save(car);
    }
}