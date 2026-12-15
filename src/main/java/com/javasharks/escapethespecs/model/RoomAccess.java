package com.javasharks.escapethespecs.model;

/** Sala consultada junto con su estado para la partida (SPEC-011). */
public record RoomAccess(Room room, RoomStatus status) {
}
