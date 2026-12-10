package com.campustech.hub.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record WorkshopRequest(
        @NotBlank(message = "El título es obligatorio") @Size(max = 150) String title,
        @NotBlank(message = "El mentor es obligatorio") @Size(max = 120) String mentorName,
        @Size(max = 1000) String description,
        @NotBlank(message = "La categoría es obligatoria") @Size(max = 80) String category,
        @NotNull(message = "La fecha de inicio es obligatoria")
        @Future(message = "La fecha de inicio debe ser futura") LocalDateTime startDate,
        @NotNull(message = "La capacidad máxima es obligatoria")
        @Min(value = 1, message = "La capacidad mínima es 1") Integer maxCapacity
) {}
