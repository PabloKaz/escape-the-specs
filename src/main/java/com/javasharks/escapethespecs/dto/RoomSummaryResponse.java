package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Datos básicos de una sala. */
@Schema(description = "Sala del laboratorio")
public record RoomSummaryResponse(
        @Schema(description = "Número de sala, de 1 a 5", example = "1")
        int number,

        @Schema(description = "Nombre de la sala", example = "Constitution Room")
        String name,

        @Schema(description = "Temática de las preguntas de la sala", example = "Principios y restricciones")
        String theme) {
}
