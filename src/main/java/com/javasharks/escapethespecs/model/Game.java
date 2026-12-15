package com.javasharks.escapethespecs.model;

import com.javasharks.escapethespecs.exception.GameFinishedException;
import com.javasharks.escapethespecs.exception.QuestionNotCurrentException;
import com.javasharks.escapethespecs.exception.RoomLockedException;
import com.javasharks.escapethespecs.exception.RoomNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Partida de Escape the Specs: agregado que contiene el estado y todas las reglas del juego.
 *
 * <p>Reglas implementadas (docs/spec.md): inicio (SPEC-001), pregunta actual (SPEC-003),
 * respuesta correcta (SPEC-004), cierre de sala y desbloqueo (SPEC-005), respuesta incorrecta
 * (SPEC-006), intentos por sala (SPEC-007), derrota (SPEC-008), victoria (SPEC-009), partida
 * terminada (SPEC-010), salas bloqueadas (SPEC-011) y pregunta vigente (SPEC-012).
 *
 * <p>Los métodos que leen o modifican el estado están sincronizados: las operaciones concurrentes
 * sobre una misma partida equivalen a procesarlas de a una (CLR-013, SPEC-017).
 */
public final class Game {

    public static final int ATTEMPTS_PER_ROOM = 3;

    private final UUID id;
    private final List<Room> rooms;

    private GameStatus status = GameStatus.IN_PROGRESS;
    private int currentRoomIndex;
    private int currentQuestionIndex;
    private int remainingAttempts = ATTEMPTS_PER_ROOM;
    private final List<String> completedQuestionIds = new ArrayList<>();
    private int completedRoomsCount;
    private AnswerOutcome lastAnswer;

    private Game(UUID id, List<Room> rooms) {
        this.id = Objects.requireNonNull(id, "id");
        this.rooms = List.copyOf(rooms);
        if (this.rooms.isEmpty()) {
            throw new IllegalArgumentException("Una partida necesita al menos una sala.");
        }
    }

    /** Inicia una partida nueva en la primera sala, primera pregunta y con 3 intentos (SPEC-001). */
    public static Game start(List<Room> rooms) {
        return new Game(UUID.randomUUID(), rooms);
    }

    public UUID id() {
        return id;
    }

    /**
     * Pregunta actual de una partida en curso (SPEC-003).
     *
     * @throws GameFinishedException si la partida terminó (SPEC-003.3)
     */
    public synchronized Question currentQuestion() {
        ensureInProgress();
        return currentQuestionInternal();
    }

    /**
     * Procesa la respuesta del jugador a la pregunta actual.
     *
     * @param questionId pregunta a la que responde el jugador (CLR-002)
     * @param selected   opción elegida, ya interpretada
     * @return resultado de la respuesta con el estado resultante
     * @throws GameFinishedException       si la partida terminó (SPEC-010)
     * @throws QuestionNotCurrentException si {@code questionId} no es la pregunta actual (SPEC-012)
     */
    public synchronized AnswerOutcome answer(String questionId, OptionLetter selected) {
        Objects.requireNonNull(selected, "selected");
        ensureInProgress();
        Question question = currentQuestionInternal();
        if (!question.id().equals(questionId)) {
            throw new QuestionNotCurrentException(questionId, question.id());
        }

        boolean correct = question.isCorrect(selected);
        boolean roomCompleted = false;
        if (correct) {
            roomCompleted = applyCorrectAnswer(question);
        } else {
            applyIncorrectAnswer();
        }

        lastAnswer = new AnswerOutcome(
                question.id(),
                selected,
                correct,
                question.correctOption(),
                remainingAttempts,
                status,
                roomCompleted,
                currentRoom(),
                status == GameStatus.IN_PROGRESS ? currentQuestionInternal().id() : null,
                completedRoomsCount);
        return lastAnswer;
    }

    /** SPEC-004, SPEC-005, SPEC-009. Devuelve {@code true} si la respuesta completó la sala. */
    private boolean applyCorrectAnswer(Question question) {
        completedQuestionIds.add(question.id());
        Room room = currentRoom();
        if (currentQuestionIndex < room.questions().size() - 1) {
            currentQuestionIndex++;
            return false;
        }
        completedRoomsCount++;
        if (currentRoomIndex < rooms.size() - 1) {
            currentRoomIndex++;
            currentQuestionIndex = 0;
            remainingAttempts = ATTEMPTS_PER_ROOM;
        } else {
            status = GameStatus.WON;
        }
        return true;
    }

    /** SPEC-006, SPEC-007, SPEC-008. */
    private void applyIncorrectAnswer() {
        remainingAttempts--;
        if (remainingAttempts == 0) {
            status = GameStatus.LOST;
        }
    }

    /**
     * Estado de una sala para esta partida (SPEC-011).
     *
     * @throws RoomNotFoundException si el número está fuera de rango (SPEC-011.3)
     */
    public synchronized RoomStatus roomStatus(int roomNumber) {
        int index = roomIndex(roomNumber);
        if (index < currentRoomIndex) {
            return RoomStatus.COMPLETED;
        }
        if (index == currentRoomIndex) {
            return status == GameStatus.WON ? RoomStatus.COMPLETED : RoomStatus.CURRENT;
        }
        return RoomStatus.LOCKED;
    }

    /**
     * Accede a una sala: solo se permite si no está bloqueada (RF-002.5, SPEC-011.1).
     *
     * @throws RoomLockedException   si la sala está bloqueada
     * @throws RoomNotFoundException si el número está fuera de rango
     */
    public synchronized RoomAccess accessRoom(int roomNumber) {
        RoomStatus roomStatus = roomStatus(roomNumber);
        Room room = rooms.get(roomNumber - 1);
        if (roomStatus == RoomStatus.LOCKED) {
            throw new RoomLockedException(room.number(), room.name());
        }
        return new RoomAccess(room, roomStatus);
    }

    /** Toma una vista consistente del estado completo de la partida (SPEC-014, CLR-013). */
    public synchronized GameSnapshot snapshot() {
        return new GameSnapshot(
                id,
                status,
                currentRoom(),
                status == GameStatus.IN_PROGRESS ? currentQuestionInternal() : null,
                remainingAttempts,
                completedQuestionIds,
                completedRoomsCount,
                lastAnswer);
    }

    public synchronized GameStatus status() {
        return status;
    }

    private Room currentRoom() {
        return rooms.get(currentRoomIndex);
    }

    private Question currentQuestionInternal() {
        return currentRoom().questions().get(currentQuestionIndex);
    }

    private int roomIndex(int roomNumber) {
        if (roomNumber < 1 || roomNumber > rooms.size()) {
            throw new RoomNotFoundException(roomNumber, rooms.size());
        }
        return roomNumber - 1;
    }

    private void ensureInProgress() {
        if (status != GameStatus.IN_PROGRESS) {
            throw new GameFinishedException(id, status);
        }
    }
}
