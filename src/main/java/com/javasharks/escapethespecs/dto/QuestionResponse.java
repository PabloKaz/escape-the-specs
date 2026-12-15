package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Pregunta actual tal como la ve el jugador. No tiene ningún campo con la opción correcta
 * (constitución, principio II; SPEC-018.1).
 */
@Schema(description = "Pregunta actual. Nunca incluye la opción correcta.")
public record QuestionResponse(
        @Schema(description = "Identificador de la pregunta; se envía al responder", example = "Q01")
        String id,

        @Schema(description = "Número de la pregunta en la partida, de 1 a 15", example = "1")
        int number,

        @Schema(description = "Número de la sala a la que pertenece", example = "1")
        int roomNumber,

        @Schema(description = "Nombre de la sala a la que pertenece", example = "Constitution Room")
        String roomName,

        @Schema(description = "Posición de la pregunta dentro de la sala, de 1 a 3", example = "1")
        int positionInRoom,

        @Schema(description = "Enunciado", example = "¿Cuál es el propósito principal de una Constitution en SDD?")
        String statement,

        @Schema(description = "Las cuatro opciones, en orden A, B, C y D")
        List<OptionResponse> options) {
}
