package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * Estado y progreso de una partida (SPEC-014). En una partida terminada, los campos de la pregunta
 * actual son {@code null} y {@code currentRoom} es la sala donde terminó.
 */
@Schema(description = "Estado y progreso de una partida")
public record GameResponse(
        @Schema(description = "Identificador de la partida", example = "3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90")
        UUID gameId,

        @Schema(description = "Estado de la partida", example = "IN_PROGRESS",
                allowableValues = {"IN_PROGRESS", "WON", "LOST"})
        String status,

        @Schema(description = "Sala actual, o la sala donde terminó la partida")
        RoomSummaryResponse currentRoom,

        @Schema(description = "Pregunta actual; null si la partida terminó", example = "Q01")
        String currentQuestionId,

        @Schema(description = "Número de la pregunta actual (1–15); null si la partida terminó", example = "1")
        Integer currentQuestionNumber,

        @Schema(description = "Posición de la pregunta actual en su sala (1–3); null si la partida terminó",
                example = "1")
        Integer positionInRoom,

        @Schema(description = "Intentos que quedan en la sala actual", example = "3")
        int remainingAttempts,

        @Schema(description = "Preguntas respondidas correctamente, en orden", example = "[\"Q01\", \"Q02\"]")
        List<String> completedQuestionIds,

        @Schema(description = "Cantidad de preguntas respondidas correctamente", example = "2")
        int completedQuestionsCount,

        @Schema(description = "Cantidad de salas completadas", example = "0")
        int completedRoomsCount,

        @Schema(description = "Última respuesta procesada; null si todavía no se respondió")
        LastAnswerResponse lastAnswer,

        @Schema(description = "Mensaje para el jugador según el estado",
                example = "Estás en la Constitution Room, pregunta 3 de 3. Te quedan 2 intentos en esta sala.")
        String message) {
}
