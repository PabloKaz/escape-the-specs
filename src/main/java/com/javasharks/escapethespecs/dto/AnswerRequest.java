package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Respuesta del jugador a la pregunta actual (SPEC-012, CLR-002). Solo se leen estos dos campos:
 * cualquier otro dato enviado por el cliente se ignora (SPEC-018.2).
 */
@Schema(description = "Respuesta del jugador a la pregunta actual")
public record AnswerRequest(
        @Schema(description = "Identificador de la pregunta que se responde", example = "Q01")
        @NotBlank(message = "El identificador de la pregunta es obligatorio.")
        String questionId,

        @Schema(description = "Opción elegida: A, B, C o D (sin distinguir mayúsculas)", example = "B")
        @NotBlank(message = "La opción es obligatoria.")
        String option) {
}
