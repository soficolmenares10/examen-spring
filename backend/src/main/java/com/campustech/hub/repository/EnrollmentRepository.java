package com.campustech.hub.repository;

import com.campustech.hub.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByUserIdAndWorkshopId(Long userId, Long workshopId);

    long countByWorkshopId(Long workshopId);

    Optional<Enrollment> findByUserIdAndWorkshopId(Long userId, Long workshopId);

    @Query("SELECT e FROM Enrollment e JOIN FETCH e.workshop JOIN FETCH e.user " +
           "WHERE e.user.id = :userId ORDER BY e.enrolledAt DESC")
    List<Enrollment> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query("SELECT e FROM Enrollment e JOIN FETCH e.workshop JOIN FETCH e.user " +
           "WHERE e.workshop.id = :workshopId ORDER BY e.enrolledAt")
    List<Enrollment> findByWorkshopIdWithDetails(@Param("workshopId") Long workshopId);

}
