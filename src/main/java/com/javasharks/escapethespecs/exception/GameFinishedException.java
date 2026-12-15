package com.javasharks.escapethespecs.exception;

import com.javasharks.escapethespecs.model.GameStatus;

import java.util.UUID;

/** La partida terminó (WON o LOST) y no admite la operación (SPEC-003.3, SPEC-010). */
public class GameFinishedException extends RuntimeException {

    private final UUID gameId;
    private final GameStatus status;

    public GameFinishedException(UUID gameId, GameStatus status) {
        super(status == GameStatus.WON
                ? "La partida ya terminó: escapaste del laboratorio. Iniciá una partida nueva para volver a jugar."
                : "La partida ya terminó: el laboratorio quedó bloqueado. Iniciá una partida nueva para volver a jugar.");
        this.gameId = gameId;
        this.status = status;
    }

    public UUID getGameId() {
        return gameId;
    }

    public GameStatus getStatus() {
        return status;
    }
}
