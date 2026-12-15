package com.javasharks.escapethespecs.exception;

import java.util.UUID;

/** No existe una partida con el identificador indicado (SPEC-019). */
public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(UUID gameId) {
        super("No existe una partida con el identificador " + gameId + ".");
    }
}
