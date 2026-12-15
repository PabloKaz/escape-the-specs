package com.javasharks.escapethespecs.model;

import java.util.Objects;

/** Opción de respuesta de una pregunta: letra y texto (data-model.md: Option). */
public record Option(OptionLetter letter, String text) {

    public Option {
        Objects.requireNonNull(letter, "letter");
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("La opción " + letter + " no tiene texto.");
        }
    }
}
