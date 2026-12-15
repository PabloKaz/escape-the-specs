package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Última respuesta procesada. Solo contiene una clave ya revelada por esa respuesta
 * (CLR-005, RT-006.3).
 */
@Schema(description = "Resultado de la última respuesta procesada. La opción correcta ya fue revelada al responder.")
public record LastAnswerResponse(
        @Schema(description = "Pregunta respondida", example = "Q01")
        String questionId,

        @Schema(description = "Opción elegida por el jugador", example = "A")
        String selectedOption,

        @Schema(description = "Si la respuesta fue correcta", example = "false")
        boolean correct,

        @Schema(description = "Opción correcta de la pregunta respondida")
        OptionResponse correctOption) {
}
