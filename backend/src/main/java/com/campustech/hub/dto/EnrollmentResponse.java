package com.campustech.hub.dto;

import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        Long workshopId,
        String workshopTitle,
        Long userId,
        String userName,
        String userEmail,
        LocalDateTime enrolledAt
) {}
