package com.javasharks.escapethespecs.model;

import java.util.List;
import java.util.UUID;

/**
 * Vista inmutable y consistente del estado de una partida, tomada de forma atómica (CLR-013).
 *
 * @param currentQuestion pregunta actual, o {@code null} si la partida terminó
 * @param lastAnswer      resultado de la última respuesta procesada, o {@code null} si no hubo
 */
public record GameSnapshot(
        UUID id,
        GameStatus status,
        Room currentRoom,
        Question currentQuestion,
        int remainingAttempts,
        List<String> completedQuestionIds,
        int completedRoomsCount,
        AnswerOutcome lastAnswer) {

    public GameSnapshot {
        completedQuestionIds = List.copyOf(completedQuestionIds);
    }
}
