package com.campustech.hub.repository;

import com.campustech.hub.controller.WorkshopRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkshopRatingRepository
        extends JpaRepository<WorkshopRating, Long> {

    boolean existsByUserIdAndWorkshopId(
            Long userId,
            Long workshopId
    );
}
