package com.javasharks.escapethespecs.dto;

import java.util.UUID;

/**
 * Retroalimentación de una respuesta procesada (SPEC-013). La opción correcta se revela solo aquí,
 * después de responder (RT-006.3).
 */
public record AnswerFeedbackResponse(
        UUID gameId,
        String questionId,
        String selectedOption,
        boolean correct,
        OptionResponse correctOption,
        int remainingAttempts,
        String status,
        int currentRoomNumber,
        String currentQuestionId,
        int completedRoomsCount,
        boolean roomCompleted,
        String message) {
}
