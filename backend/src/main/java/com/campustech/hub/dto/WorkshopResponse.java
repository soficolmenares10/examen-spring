package com.campustech.hub.dto;

import com.campustech.hub.model.WorkshopStatus;
import java.time.LocalDateTime;

public record WorkshopResponse(
        Long id,
        String title,
        String mentorName,
        String description,
        String category,
        LocalDateTime startDate,
        Integer maxCapacity,
        Long availableSpots,
        WorkshopStatus status
) {}
