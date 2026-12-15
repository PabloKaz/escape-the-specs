package com.javasharks.escapethespecs.model;

import java.util.List;
import java.util.Objects;

/**
 * Pregunta de opción múltiple (SPEC-002, data-model.md: Question).
 *
 * <p>{@code correctLetter} es información reservada del backend: ningún DTO de consulta la expone
 * (constitución, principio II; SPEC-018).
 */
public record Question(
        String id,
        int number,
        int roomNumber,
        int positionInRoom,
        String statement,
        List<Option> options,
        OptionLetter correctLetter) {

    public static final int OPTIONS_PER_QUESTION = 4;

    public Question {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(correctLetter, "correctLetter");
        if (statement == null || statement.isBlank()) {
            throw new IllegalArgumentException("La pregunta " + id + " no tiene enunciado.");
        }
        options = List.copyOf(options);
        if (options.size() != OPTIONS_PER_QUESTION) {
            throw new IllegalArgumentException("La pregunta " + id + " debe tener exactamente 4 opciones.");
        }
        OptionLetter[] expected = OptionLetter.values();
        for (int i = 0; i < OPTIONS_PER_QUESTION; i++) {
            if (options.get(i).letter() != expected[i]) {
                throw new IllegalArgumentException("Las opciones de " + id + " deben ser A, B, C y D en orden.");
            }
        }
        if (positionInRoom < 1 || positionInRoom > Room.QUESTIONS_PER_ROOM) {
            throw new IllegalArgumentException("Posición inválida para la pregunta " + id + ".");
        }
    }

    public boolean isCorrect(OptionLetter selected) {
        return correctLetter == selected;
    }

    public Option correctOption() {
        return options.get(correctLetter.ordinal());
    }
}
