package com.campustech.hub.service;

import com.campustech.hub.dto.WorkshopResourceRequest;
import com.campustech.hub.dto.WorkshopResourceResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopResource;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.WorkshopRepository;
import com.campustech.hub.repository.WorkshopResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkshopResourceService {
    private final WorkshopRepository workshopRepository;
    private final WorkshopResourceRepository workshopResourceRepository;

    public WorkshopResourceService(WorkshopRepository workshopRepository, WorkshopResourceRepository workshopResourceRepository) {
        this.workshopRepository = workshopRepository;
        this.workshopResourceRepository = workshopResourceRepository;
    }

    @Transactional
    public WorkshopResourceResponse addResource(
            Long workshopId, WorkshopResourceRequest request) {
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Taller no encontrado con id " + workshopId));

        if (workshop.getStatus() == WorkshopStatus.CANCELADO) {
            throw new BusinessRuleException(
                    "No se pueden agregar recursos a un taller cancelado");
        }

        WorkshopResource resource = new WorkshopResource(
                request.title(),
                request.resourceUrl(),
                workshop
        );

        WorkshopResource saved = workshopResourceRepository.save(resource);

        return new WorkshopResourceResponse(
                saved.getId(),
                saved.getTitle(),
                saved.getResourceUrl(),
                saved.getWorkshop().getId()
        );
    }

    @Transactional(readOnly = true)
    public List<WorkshopResourceResponse> getResourcesByWorkshop(Long workshopId) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException(
                    "Taller no encontrado con id " + workshopId);
        }

        return workshopResourceRepository.findByWorkshopId(workshopId)
                .stream()
                .map(resource -> new WorkshopResourceResponse(
                        resource.getId(),
                        resource.getTitle(),
                        resource.getResourceUrl(),
                        resource.getWorkshop().getId()
                ))
                .toList();
    }
}



