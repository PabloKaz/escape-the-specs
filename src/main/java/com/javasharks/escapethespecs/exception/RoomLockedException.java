package com.javasharks.escapethespecs.exception;

/** Se intentó acceder a una sala bloqueada (SPEC-011, CLR-003). */
public class RoomLockedException extends RuntimeException {

    public RoomLockedException(int roomNumber, String roomName) {
        super("La sala " + roomNumber + " (" + roomName + ") está bloqueada. "
                + "Completá la sala actual para desbloquearla.");
    }
}
