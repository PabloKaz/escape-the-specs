package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Partida recién creada junto con su primera pregunta (SPEC-001). */
@Schema(description = "Partida recién creada y su primera pregunta")
public record StartGameResponse(
        @Schema(description = "Estado inicial de la partida")
        GameResponse game,

        @Schema(description = "Primera pregunta (Q01)")
        QuestionResponse currentQuestion) {
}
