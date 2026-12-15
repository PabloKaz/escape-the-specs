package com.javasharks.escapethespecs.exception;

/** La opción enviada no es A, B, C ni D (SPEC-012, CLR-001). */
public class InvalidOptionException extends RuntimeException {

    private final String rawValue;

    public InvalidOptionException(String rawValue) {
        super("La opción '" + rawValue + "' no es válida. Elegí una de las opciones A, B, C o D.");
        this.rawValue = rawValue;
    }

    public String getRawValue() {
        return rawValue;
    }
}
