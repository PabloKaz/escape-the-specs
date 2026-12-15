package com.javasharks.escapethespecs.model;

import com.javasharks.escapethespecs.exception.InvalidOptionException;

import java.util.Locale;

/** Letra que identifica una opción de respuesta (sección 3.1 del enunciado). */
public enum OptionLetter {
    A, B, C, D;

    /**
     * Interpreta la opción enviada por el jugador ignorando espacios alrededor y mayúsculas
     * (CLR-011). Cualquier otro valor es un error de formato, no un intento fallido (CLR-001).
     *
     * @throws InvalidOptionException si el valor no corresponde a A, B, C ni D
     */
    public static OptionLetter parse(String raw) {
        if (raw == null) {
            throw new InvalidOptionException(null);
        }
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "A" -> A;
            case "B" -> B;
            case "C" -> C;
            case "D" -> D;
            default -> throw new InvalidOptionException(raw);
        };
    }
}
