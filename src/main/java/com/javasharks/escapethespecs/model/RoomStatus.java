package com.javasharks.escapethespecs.model;

/** Estado de una sala dentro de una partida (SPEC-011, CLR-003). */
public enum RoomStatus {
    /** Sus tres preguntas se respondieron correctamente. */
    COMPLETED,
    /** Es la sala actual (también la sala donde se perdió, CLR-009). */
    CURRENT,
    /** Todavía no se desbloqueó. */
    LOCKED
}
