package com.quick.carrentify.service;

import com.quick.carrentify.dto.IncidentDTO;
import java.util.List;

public interface IncidentService {
    List<IncidentDTO> getAllIncidents();
    IncidentDTO getIncidentById(Long id);
    IncidentDTO createIncident(IncidentDTO incidentDTO);
    IncidentDTO updateIncident(IncidentDTO incidentDTO);
    void deleteIncident(Long id);
}