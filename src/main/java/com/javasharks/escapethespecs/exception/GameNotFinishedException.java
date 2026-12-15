package com.javasharks.escapethespecs.exception;

import java.util.UUID;

/** Se pidió el resultado final de una partida en curso (SPEC-015.3, CLR-007). */
public class GameNotFinishedException extends RuntimeException {

    public GameNotFinishedException(UUID gameId) {
        super("La partida " + gameId + " todavía está en curso: el resultado final estará disponible "
                + "cuando termine. Consultá el progreso para ver su estado actual.");
    }
}
