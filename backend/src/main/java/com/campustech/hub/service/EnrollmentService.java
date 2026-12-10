package com.campustech.hub.service;

import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.exception.DuplicateEnrollmentException;
import com.campustech.hub.exception.InvalidWorkshopStateException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.exception.WorkshopFullException;
import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final WorkshopRepository workshopRepository;
    private final UserRepository userRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             WorkshopRepository workshopRepository,
                             UserRepository userRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.workshopRepository = workshopRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public EnrollmentResponse enroll(Long workshopId, String userEmail) {
        User user = findUser(userEmail);
        // SELECT ... FOR UPDATE: una sola inscripción a la vez por taller
        Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Taller no encontrado con id " + workshopId));

        if (workshop.getStatus() != WorkshopStatus.PROGRAMADO) {
            throw new InvalidWorkshopStateException("Solo puedes inscribirte en talleres PROGRAMADOS");
        }
        if (enrollmentRepository.existsByUserIdAndWorkshopId(user.getId(), workshopId)) {
            throw new DuplicateEnrollmentException("Ya estás inscrito en este taller");
        }
        if (enrollmentRepository.countByWorkshopId(workshopId) >= workshop.getMaxCapacity()) {
            throw new WorkshopFullException("El taller no tiene cupos disponibles");
        }

        Enrollment saved = enrollmentRepository.saveAndFlush(new Enrollment(user, workshop));
        return toResponse(saved);
    }

    @Transactional
    public void cancel(Long workshopId, String userEmail) {
        User user = findUser(userEmail);
        Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Taller no encontrado con id " + workshopId));

        if (workshop.getStatus() != WorkshopStatus.PROGRAMADO) {
            throw new InvalidWorkshopStateException("Solo puedes cancelar en talleres PROGRAMADOS");
        }
        Enrollment enrollment = enrollmentRepository.findByUserIdAndWorkshopId(user.getId(), workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("No estás inscrito en este taller"));

        enrollmentRepository.delete(enrollment);   // el cupo se libera porque se calcula por conteo
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> myEnrollments(String userEmail) {
        User user = findUser(userEmail);
        return enrollmentRepository.findByUserIdWithDetails(user.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> byWorkshop(Long workshopId) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Taller no encontrado con id " + workshopId);
        }
        return enrollmentRepository.findByWorkshopIdWithDetails(workshopId)
                .stream().map(this::toResponse).toList();
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + email));
    }

    private EnrollmentResponse toResponse(Enrollment e) {
        return new EnrollmentResponse(e.getId(), e.getWorkshop().getId(), e.getWorkshop().getTitle(),
                e.getUser().getId(), e.getUser().getName(), e.getUser().getEmail(), e.getEnrolledAt());
    }
}
