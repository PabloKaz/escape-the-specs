package com.javasharks.escapethespecs.dto;

import java.util.List;

/**
 * Pregunta actual tal como la ve el jugador. No tiene ningún campo con la opción correcta
 * (constitución, principio II; SPEC-018.1).
 */
public record QuestionResponse(
        String id,
        int number,
        int roomNumber,
        String roomName,
        int positionInRoom,
        String statement,
        List<OptionResponse> options) {
}
