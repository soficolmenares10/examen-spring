package com.campustech.hub.dto;

public record RatingRequest(

        @NotNull(message = "El puntaje es obligatorio")
        @Min(value = 1, message = "El puntaje mínimo es 1")
        @Max(value = 5, message = "El puntaje máximo es 5")
        Integer score,

        @Size(max = 200, message = "El comentario no puede superar 200 caracteres")
        String comment

) {}