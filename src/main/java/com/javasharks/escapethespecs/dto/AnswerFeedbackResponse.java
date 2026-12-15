package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Retroalimentación de una respuesta procesada (SPEC-013). La opción correcta se revela solo aquí,
 * después de responder (RT-006.3).
 */
@Schema(description = "Retroalimentación de una respuesta procesada, con el estado resultante de la partida")
public record AnswerFeedbackResponse(
        @Schema(description = "Identificador de la partida", example = "3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90")
        UUID gameId,

        @Schema(description = "Pregunta respondida", example = "Q01")
        String questionId,

        @Schema(description = "Opción elegida, ya normalizada a mayúscula", example = "A")
        String selectedOption,

        @Schema(description = "Si la respuesta fue correcta", example = "false")
        boolean correct,

        @Schema(description = "Opción correcta de la pregunta respondida, revelada después de responder")
        OptionResponse correctOption,

        @Schema(description = "Intentos que quedan en la sala actual", example = "2")
        int remainingAttempts,

        @Schema(description = "Estado de la partida después de responder", example = "IN_PROGRESS",
                allowableValues = {"IN_PROGRESS", "WON", "LOST"})
        String status,

        @Schema(description = "Sala actual después de responder", example = "1")
        int currentRoomNumber,

        @Schema(description = "Pregunta actual después de responder; null si la partida terminó", example = "Q01")
        String currentQuestionId,

        @Schema(description = "Salas completadas después de responder", example = "0")
        int completedRoomsCount,

        @Schema(description = "Si esta respuesta completó una sala", example = "false")
        boolean roomCompleted,

        @Schema(description = "Mensaje para el jugador",
                example = "Respuesta incorrecta. La opción correcta era B. Te quedan 2 intentos en esta sala.")
        String message) {
}
