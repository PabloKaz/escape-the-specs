package com.javasharks.escapethespecs.dto;

import java.util.UUID;

/** Resultado de una partida terminada (SPEC-015, CLR-007). */
public record FinalResultResponse(UUID gameId, String result, int completedRoomsCount, String message) {
}
