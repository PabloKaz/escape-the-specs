package com.javasharks.escapethespecs.dto;

/** Partida recién creada junto con su primera pregunta (SPEC-001). */
public record StartGameResponse(GameResponse game, QuestionResponse currentQuestion) {
}
