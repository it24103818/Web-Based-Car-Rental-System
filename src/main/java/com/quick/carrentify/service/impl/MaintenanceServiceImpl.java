
package com.quick.carrentify.service.impl;

import com.quick.carrentify.dto.MaintenanceDTO;
import com.quick.carrentify.entity.Maintenance;
import com.quick.carrentify.enums.MaintenanceStatus;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.exception.ValidationException;
import com.quick.carrentify.repository.CarRepository;
import com.quick.carrentify.repository.MaintenanceRepository;
import com.quick.carrentify.service.MaintenanceService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaintenanceServiceImpl implements MaintenanceService {

    private static final Logger logger = LoggerFactory.getLogger(MaintenanceServiceImpl.class);

    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public List<MaintenanceDTO> getAllMaintenances() {
        try {
            logger.debug("Fetching all maintenance records");
            return maintenanceRepository.findAll().stream()
                    .map(maintenance -> modelMapper.map(maintenance, MaintenanceDTO.class))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error fetching all maintenance records", e);
            throw new RuntimeException("Failed to retrieve maintenance records: " + e.getMessage());
        }
    }

    @Override
    public MaintenanceDTO getMaintenanceById(Long id) {
        try {
            logger.debug("Fetching maintenance record with id: {}", id);
            Maintenance maintenance = maintenanceRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Maintenance", "id", id));
            return modelMapper.map(maintenance, MaintenanceDTO.class);
        } catch (ResourceNotFoundException e) {
            logger.error("Maintenance not found: {}", id, e);
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching maintenance by ID: {}", id, e);
            throw new RuntimeException("Failed to retrieve maintenance: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public MaintenanceDTO createMaintenance(MaintenanceDTO maintenanceDTO) {
        try {
            // Log input for debugging
            logger.debug("Creating maintenance with data: carId={}, serviceDate={}, description={}, cost={}, status={}",
                    maintenanceDTO.getCarId(), maintenanceDTO.getServiceDate(), maintenanceDTO.getDescription(),
                    maintenanceDTO.getCost(), maintenanceDTO.getStatus());

            // Validate inputs
            if (maintenanceDTO.getCarId() == null || maintenanceDTO.getServiceDate() == null ||
                    maintenanceDTO.getDescription() == null || maintenanceDTO.getCost() == null) {
                throw new ValidationException("All maintenance fields are required: carId, serviceDate, description, cost");
            }
            if (maintenanceDTO.getServiceDate().isAfter(LocalDate.now())) {
                throw new ValidationException("Service date cannot be in the future");
            }
            if (!carRepository.existsById(maintenanceDTO.getCarId())) {
                logger.error("Car with id {} does not exist", maintenanceDTO.getCarId());
                throw new ResourceNotFoundException("Car", "id", maintenanceDTO.getCarId());
            }
            if (maintenanceDTO.getStatus() == null) {
                maintenanceDTO.setStatus(MaintenanceStatus.PENDING); // Ensure default status
            }

            Maintenance maintenance = modelMapper.map(maintenanceDTO, Maintenance.class);
            maintenance = maintenanceRepository.save(maintenance);
            logger.info("Maintenance created: {}", maintenance.getId());
            return modelMapper.map(maintenance, MaintenanceDTO.class);
        } catch (ValidationException | ResourceNotFoundException e) {
            logger.error("Error creating maintenance", e);
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error creating maintenance", e);
            throw new RuntimeException("Failed to create maintenance: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public MaintenanceDTO updateMaintenance(MaintenanceDTO maintenanceDTO) {
        try {
            // Log input for debugging
            logger.debug("Updating maintenance with data: id={}, carId={}, serviceDate={}, description={}, cost={}, status={}",
                    maintenanceDTO.getId(), maintenanceDTO.getCarId(), maintenanceDTO.getServiceDate(),
                    maintenanceDTO.getDescription(), maintenanceDTO.getCost(), maintenanceDTO.getStatus());

            Maintenance existingMaintenance = maintenanceRepository.findById(maintenanceDTO.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Maintenance", "id", maintenanceDTO.getId()));

            // Validate inputs
            if (maintenanceDTO.getCarId() == null || maintenanceDTO.getServiceDate() == null ||
                    maintenanceDTO.getDescription() == null || maintenanceDTO.getCost() == null) {
                throw new ValidationException("All maintenance fields are required: carId, serviceDate, description, cost");
            }
            if (maintenanceDTO.getServiceDate().isAfter(LocalDate.now())) {
                throw new ValidationException("Service date cannot be in the future");
            }
            if (!carRepository.existsById(maintenanceDTO.getCarId())) {
                logger.error("Car with id {} does not exist", maintenanceDTO.getCarId());
                throw new ResourceNotFoundException("Car", "id", maintenanceDTO.getCarId());
            }
            if (maintenanceDTO.getStatus() == null) {
                maintenanceDTO.setStatus(MaintenanceStatus.PENDING); // Ensure default status
            }

            modelMapper.map(maintenanceDTO, existingMaintenance);
            existingMaintenance = maintenanceRepository.save(existingMaintenance);
            logger.info("Maintenance updated: {}", maintenanceDTO.getId());
            return modelMapper.map(existingMaintenance, MaintenanceDTO.class);
        } catch (ValidationException | ResourceNotFoundException e) {
            logger.error("Error updating maintenance: {}", maintenanceDTO.getId(), e);
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error updating maintenance: {}", maintenanceDTO.getId(), e);
            throw new RuntimeException("Failed to update maintenance: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteMaintenance(Long id) {
        try {
            logger.debug("Deleting maintenance with id: {}", id);
            if (!maintenanceRepository.existsById(id)) {
                throw new ResourceNotFoundException("Maintenance", "id", id);
            }
            maintenanceRepository.deleteById(id);
            logger.info("Maintenance deleted: {}", id);
        } catch (ResourceNotFoundException e) {
            logger.error("Maintenance not found for deletion: {}", id, e);
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting maintenance: {}", id, e);
            throw new RuntimeException("Failed to delete maintenance: " + e.getMessage());
        }
    }

    @Override
    public List<MaintenanceDTO> getMaintenancesByCarId(Long carId) {
        try {
            logger.debug("Fetching maintenance records for carId: {}", carId);
            if (!carRepository.existsById(carId)) {
                logger.error("Car with id {} does not exist", carId);
                throw new ResourceNotFoundException("Car", "id", carId);
            }
            return maintenanceRepository.findByCarId(carId).stream()
                    .map(maintenance -> modelMapper.map(maintenance, MaintenanceDTO.class))
                    .collect(Collectors.toList());
        } catch (ResourceNotFoundException e) {
            logger.error("Error fetching maintenance records for car: {}", carId, e);
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching maintenance records for car: {}", carId, e);
            throw new RuntimeException("Failed to retrieve maintenance records for car: " + e.getMessage());
        }
    }
}