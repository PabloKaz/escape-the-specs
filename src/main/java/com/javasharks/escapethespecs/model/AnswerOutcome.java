package com.javasharks.escapethespecs.model;

/**
 * Resultado de una respuesta procesada (SPEC-013, data-model.md: AnswerOutcome).
 *
 * <p>Se construye dentro de la misma sección sincronizada que aplica la respuesta, por lo que
 * describe un estado consistente de la partida inmediatamente después de responder.
 *
 * @param questionId        pregunta respondida
 * @param selectedLetter    opción elegida por el jugador
 * @param correct           si la opción elegida era la correcta
 * @param correctOption     opción correcta, revelada recién ahora (RT-006.3)
 * @param remainingAttempts intentos que quedan en la sala actual
 * @param statusAfter       estado de la partida después de responder
 * @param roomCompleted     si la respuesta completó una sala
 * @param currentRoom       sala actual después de responder
 * @param currentQuestionId pregunta actual después de responder, o {@code null} si la partida terminó
 * @param completedRoomsCount salas completadas después de responder
 */
public record AnswerOutcome(
        String questionId,
        OptionLetter selectedLetter,
        boolean correct,
        Option correctOption,
        int remainingAttempts,
        GameStatus statusAfter,
        boolean roomCompleted,
        Room currentRoom,
        String currentQuestionId,
        int completedRoomsCount) {
}
