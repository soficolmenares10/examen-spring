package com.campustech.hub.service;

import com.campustech.hub.dto.WorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.exception.InvalidWorkshopStateException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final EnrollmentRepository enrollmentRepository;

    public WorkshopService(WorkshopRepository workshopRepository,
                           EnrollmentRepository enrollmentRepository) {
        this.workshopRepository = workshopRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public WorkshopResponse create(WorkshopRequest request) {
        Workshop workshop = new Workshop();
        apply(workshop, request);
        workshop.setStatus(WorkshopStatus.PROGRAMADO);
        return toResponse(workshopRepository.save(workshop));
    }

    @Transactional(readOnly = true)
    public List<WorkshopResponse> list(WorkshopStatus status, String category) {
        List<Workshop> workshops;
        boolean hasCategory = category != null && !category.isBlank();
        if (status != null && hasCategory) {
            workshops = workshopRepository.findByStatusAndCategory(status, category);
        } else if (status != null) {
            workshops = workshopRepository.findByStatus(status);
        } else if (hasCategory) {
            workshops = workshopRepository.findByCategory(category);
        } else {
            workshops = workshopRepository.findAll();
        }
        return workshops.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public WorkshopResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public WorkshopResponse update(Long id, WorkshopRequest request) {
        Workshop workshop = findOrThrow(id);
        long enrolled = enrollmentRepository.countByWorkshopId(id);
        if (request.maxCapacity() < enrolled) {
            throw new InvalidWorkshopStateException(
                    "La capacidad no puede ser menor a los inscritos actuales (" + enrolled + ")");
        }
        apply(workshop, request);
        return toResponse(workshopRepository.save(workshop));
    }

    @Transactional
    public WorkshopResponse updateStatus(Long id, WorkshopStatus status) {
        Workshop workshop = findOrThrow(id);
        workshop.setStatus(status);
        return toResponse(workshopRepository.save(workshop));
    }

    private Workshop findOrThrow(Long id) {
        return workshopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Taller no encontrado con id " + id));
    }

    private void apply(Workshop workshop, WorkshopRequest r) {
        workshop.setTitle(r.title());
        workshop.setMentorName(r.mentorName().strip());
        workshop.setDescription(r.description());
        workshop.setCategory(r.category());
        workshop.setStartDate(r.startDate());
        workshop.setMaxCapacity(r.maxCapacity());
    }

    private WorkshopResponse toResponse(Workshop w) {
        long enrolled = enrollmentRepository.countByWorkshopId(w.getId());
        long available = Math.max(0, w.getMaxCapacity() - enrolled);
        return new WorkshopResponse(w.getId(), w.getTitle(), w.getMentorName(), w.getDescription(), w.getCategory(),
                w.getStartDate(), w.getMaxCapacity(), available, w.getStatus());
    }
}
