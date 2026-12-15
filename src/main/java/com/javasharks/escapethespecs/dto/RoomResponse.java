package com.javasharks.escapethespecs.dto;

/** Sala accesible y su estado para la partida: COMPLETED o CURRENT (SPEC-011). */
public record RoomResponse(int number, String name, String theme, String status) {
}
