package com.javasharks.escapethespecs.exception;

/** El número de sala está fuera del rango 1–5 (SPEC-011.3). */
public class RoomNotFoundException extends RuntimeException {

    public RoomNotFoundException(int roomNumber, int roomCount) {
        super("La sala " + roomNumber + " no existe. Las salas van de la 1 a la " + roomCount + ".");
    }
}
