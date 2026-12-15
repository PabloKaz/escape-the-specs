package com.javasharks.escapethespecs.dto;

import java.util.List;
import java.util.UUID;

/**
 * Estado y progreso de una partida (SPEC-014). En una partida terminada, los campos de la pregunta
 * actual son {@code null} y {@code currentRoom} es la sala donde terminó.
 */
public record GameResponse(
        UUID gameId,
        String status,
        RoomSummaryResponse currentRoom,
        String currentQuestionId,
        Integer currentQuestionNumber,
        Integer positionInRoom,
        int remainingAttempts,
        List<String> completedQuestionIds,
        int completedQuestionsCount,
        int completedRoomsCount,
        LastAnswerResponse lastAnswer,
        String message) {
}
