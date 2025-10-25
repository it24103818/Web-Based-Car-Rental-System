package com.quick.carrentify.service;

import com.quick.carrentify.dto.MaintenanceDTO;

import java.util.List;

public interface MaintenanceService {
    List<MaintenanceDTO> getAllMaintenances();
    MaintenanceDTO getMaintenanceById(Long id);
    MaintenanceDTO createMaintenance(MaintenanceDTO maintenanceDTO);
    MaintenanceDTO updateMaintenance(MaintenanceDTO maintenanceDTO);
    void deleteMaintenance(Long id);
    List<MaintenanceDTO> getMaintenancesByCarId(Long carId);
}