package com.quick.carrentify.service.impl;

import com.quick.carrentify.dto.IncidentDTO;
import com.quick.carrentify.entity.Incident;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.repository.IncidentRepository;
import com.quick.carrentify.service.IncidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class IncidentServiceImpl implements IncidentService {

    private static final Logger logger = LoggerFactory.getLogger(IncidentServiceImpl.class);

    @Autowired
    private IncidentRepository incidentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<IncidentDTO> getAllIncidents() {
        logger.info("Fetching all incidents");
        List<Incident> incidents = incidentRepository.findAll();
        logger.debug("Found {} incidents", incidents.size());
        return incidents.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentDTO getIncidentById(Long id) {
        logger.info("Fetching incident with id: {}", id);
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found with id: " + id));
        logger.debug("Found incident: {}", incident);
        return mapToDTO(incident);
    }

    @Override
    @Transactional
    public IncidentDTO createIncident(IncidentDTO incidentDTO) {
        logger.info("Creating incident for carId: {}", incidentDTO.getCarId());
        if (incidentDTO.getIncidentDate() == null) {
            incidentDTO.setIncidentDate(LocalDate.now()); // Default to October 21, 2025
        }
        if (incidentDTO.getStatus() == null) {
            incidentDTO.setStatus("PENDING"); // Match default in DB
        }
        Incident incident = mapToEntity(incidentDTO);
        incident = incidentRepository.save(incident);
        logger.info("Created incident with id: {}", incident.getId());
        return mapToDTO(incident);
    }

    @Override
    @Transactional
    public IncidentDTO updateIncident(IncidentDTO incidentDTO) {
        logger.info("Updating incident with id: {}", incidentDTO.getId());
        Incident existingIncident = incidentRepository.findById(incidentDTO.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found with id: " + incidentDTO.getId()));
        Incident updatedIncident = mapToEntity(incidentDTO);
        updatedIncident.setId(existingIncident.getId());
        updatedIncident.setCreatedAt(existingIncident.getCreatedAt()); // Preserve created_at
        updatedIncident = incidentRepository.save(updatedIncident);
        logger.info("Updated incident with id: {}", updatedIncident.getId());
        return mapToDTO(updatedIncident);
    }

    @Override
    @Transactional
    public void deleteIncident(Long id) {
        logger.info("Deleting incident with id: {}", id);
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found with id: " + id));
        incidentRepository.delete(incident);
        logger.info("Deleted incident with id: {}", id);
    }

    private IncidentDTO mapToDTO(Incident incident) {
        IncidentDTO dto = new IncidentDTO();
        dto.setId(incident.getId());
        dto.setCarId(incident.getCarId());
        dto.setBookingId(incident.getBookingId());
        dto.setDescription(incident.getDescription());
        dto.setIncidentDate(incident.getIncidentDate());
        dto.setCost(incident.getCost());
        dto.setStatus(incident.getStatus());
        return dto;
    }

    private Incident mapToEntity(IncidentDTO dto) {
        Incident incident = new Incident();
        if (dto.getId() != null) {
            incident.setId(dto.getId());
        }
        incident.setCarId(dto.getCarId());
        incident.setBookingId(dto.getBookingId());
        incident.setDescription(dto.getDescription());
        incident.setIncidentDate(dto.getIncidentDate());
        incident.setCost(dto.getCost());
        incident.setStatus(dto.getStatus());
        return incident;
    }
}