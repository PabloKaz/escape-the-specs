package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Sala accesible y su estado para la partida: COMPLETED o CURRENT (SPEC-011). */
@Schema(description = "Sala accesible de la partida. Las salas bloqueadas no se devuelven (409 ROOM_LOCKED).")
public record RoomResponse(
        @Schema(description = "Número de sala, de 1 a 5", example = "1")
        int number,

        @Schema(description = "Nombre de la sala", example = "Constitution Room")
        String name,

        @Schema(description = "Temática de las preguntas de la sala", example = "Principios y restricciones")
        String theme,

        @Schema(description = "COMPLETED si sus tres preguntas se respondieron bien; CURRENT si es la sala actual",
                example = "COMPLETED", allowableValues = {"COMPLETED", "CURRENT"})
        String status) {
}
