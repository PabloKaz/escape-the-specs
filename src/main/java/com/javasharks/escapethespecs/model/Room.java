package com.javasharks.escapethespecs.model;

import java.util.List;

/** Sala del laboratorio con sus tres preguntas en orden (SPEC-002, data-model.md: Room). */
public record Room(int number, String name, String theme, List<Question> questions) {

    public static final int QUESTIONS_PER_ROOM = 3;

    public Room {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("La sala " + number + " no tiene nombre.");
        }
        questions = List.copyOf(questions);
        if (questions.size() != QUESTIONS_PER_ROOM) {
            throw new IllegalArgumentException("La sala " + number + " debe tener exactamente 3 preguntas.");
        }
        for (int i = 0; i < QUESTIONS_PER_ROOM; i++) {
            Question question = questions.get(i);
            if (question.roomNumber() != number || question.positionInRoom() != i + 1) {
                throw new IllegalArgumentException("La pregunta " + question.id()
                        + " no corresponde a la posición " + (i + 1) + " de la sala " + number + ".");
            }
        }
    }

    public Question question(int positionInRoom) {
        return questions.get(positionInRoom - 1);
    }
}
