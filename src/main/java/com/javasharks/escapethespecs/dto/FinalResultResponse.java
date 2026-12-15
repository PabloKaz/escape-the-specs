package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/** Resultado de una partida terminada (SPEC-015, CLR-007). */
@Schema(description = "Resultado de una partida terminada")
public record FinalResultResponse(
        @Schema(description = "Identificador de la partida", example = "3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90")
        UUID gameId,

        @Schema(description = "Resultado", example = "LOST", allowableValues = {"WON", "LOST"})
        String result,

        @Schema(description = "Cantidad de salas completadas", example = "2")
        int completedRoomsCount,

        @Schema(description = "Mensaje final para el jugador",
                example = "El laboratorio quedó bloqueado en la Clarification Room.")
        String message) {
}
