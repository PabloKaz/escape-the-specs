package com.javasharks.escapethespecs.model;

/** Estado de una partida (RF-001, RF-006, RT-004). */
public enum GameStatus {
    IN_PROGRESS,
    WON,
    LOST;

    public boolean isFinished() {
        return this != IN_PROGRESS;
    }
}
