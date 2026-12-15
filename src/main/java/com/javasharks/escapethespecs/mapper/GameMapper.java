package com.javasharks.escapethespecs.mapper;

import com.javasharks.escapethespecs.dto.AnswerFeedbackResponse;
import com.javasharks.escapethespecs.dto.FinalResultResponse;
import com.javasharks.escapethespecs.dto.GameResponse;
import com.javasharks.escapethespecs.dto.LastAnswerResponse;
import com.javasharks.escapethespecs.dto.OptionResponse;
import com.javasharks.escapethespecs.dto.QuestionResponse;
import com.javasharks.escapethespecs.dto.RoomResponse;
import com.javasharks.escapethespecs.dto.RoomSummaryResponse;
import com.javasharks.escapethespecs.dto.StartGameResponse;
import com.javasharks.escapethespecs.model.AnswerOutcome;
import com.javasharks.escapethespecs.model.Game;
import com.javasharks.escapethespecs.model.GameSnapshot;
import com.javasharks.escapethespecs.model.GameStatus;
import com.javasharks.escapethespecs.model.Option;
import com.javasharks.escapethespecs.model.Question;
import com.javasharks.escapethespecs.model.Room;
import com.javasharks.escapethespecs.model.RoomAccess;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Traduce el modelo a los DTOs de la API y redacta los mensajes en español para el jugador
 * (CLR-012, CLR-015).
 *
 * <p>Garantía de diseño (constitución, principio II): la letra correcta solo se copia a un DTO
 * desde un {@link AnswerOutcome}, es decir, después de que el jugador respondió esa pregunta.
 * {@link #toQuestionResponse(GameSnapshot)} nunca lee {@code Question.correctLetter}.
 */
@Component
public class GameMapper {

    public StartGameResponse toStartGameResponse(GameSnapshot snapshot) {
        return new StartGameResponse(toGameResponse(snapshot), toQuestionResponse(snapshot));
    }

    public GameResponse toGameResponse(GameSnapshot snapshot) {
        Question current = snapshot.currentQuestion();
        AnswerOutcome last = snapshot.lastAnswer();
        return new GameResponse(
                snapshot.id(),
                snapshot.status().name(),
                toRoomSummary(snapshot.currentRoom()),
                current == null ? null : current.id(),
                current == null ? null : current.number(),
                current == null ? null : current.positionInRoom(),
                snapshot.remainingAttempts(),
                snapshot.completedQuestionIds(),
                snapshot.completedQuestionIds().size(),
                snapshot.completedRoomsCount(),
                last == null ? null : toLastAnswer(last),
                gameMessage(snapshot));
    }

    /** Pregunta actual de la partida, sin la opción correcta (SPEC-003, SPEC-018). */
    public QuestionResponse toQuestionResponse(GameSnapshot snapshot) {
        Question question = snapshot.currentQuestion();
        return new QuestionResponse(
                question.id(),
                question.number(),
                question.roomNumber(),
                snapshot.currentRoom().name(),
                question.positionInRoom(),
                question.statement(),
                question.options().stream().map(this::toOption).toList());
    }

    public AnswerFeedbackResponse toFeedback(UUID gameId, AnswerOutcome outcome) {
        return new AnswerFeedbackResponse(
                gameId,
                outcome.questionId(),
                outcome.selectedLetter().name(),
                outcome.correct(),
                toOption(outcome.correctOption()),
                outcome.remainingAttempts(),
                outcome.statusAfter().name(),
                outcome.currentRoom().number(),
                outcome.currentQuestionId(),
                outcome.completedRoomsCount(),
                outcome.roomCompleted(),
                feedbackMessage(outcome));
    }

    public RoomResponse toRoomResponse(RoomAccess access) {
        Room room = access.room();
        return new RoomResponse(room.number(), room.name(), room.theme(), access.status().name());
    }

    public FinalResultResponse toFinalResult(GameSnapshot snapshot) {
        return new FinalResultResponse(
                snapshot.id(),
                snapshot.status().name(),
                snapshot.completedRoomsCount(),
                finalMessage(snapshot));
    }

    private RoomSummaryResponse toRoomSummary(Room room) {
        return new RoomSummaryResponse(room.number(), room.name(), room.theme());
    }

    private OptionResponse toOption(Option option) {
        return new OptionResponse(option.letter().name(), option.text());
    }

    private LastAnswerResponse toLastAnswer(AnswerOutcome outcome) {
        return new LastAnswerResponse(
                outcome.questionId(),
                outcome.selectedLetter().name(),
                outcome.correct(),
                toOption(outcome.correctOption()));
    }

    // ----- Mensajes (CLR-015: español; nombres de sala en inglés como en el enunciado) -----

    String gameMessage(GameSnapshot snapshot) {
        Room room = snapshot.currentRoom();
        return switch (snapshot.status()) {
            case WON -> escapedMessage(snapshot.completedRoomsCount());
            case LOST -> lockedMessage(room);
            case IN_PROGRESS -> snapshot.lastAnswer() == null
                    ? "Despertaste en el laboratorio. Estás en la " + room.name() + "."
                    : "Estás en la " + room.name() + ", pregunta " + snapshot.currentQuestion().positionInRoom()
                            + " de " + room.questions().size() + ". " + attemptsLeft(snapshot.remainingAttempts());
        };
    }

    String feedbackMessage(AnswerOutcome outcome) {
        if (outcome.correct()) {
            if (outcome.statusAfter() == GameStatus.WON) {
                return "¡Correcto! " + escapedMessage(outcome.completedRoomsCount());
            }
            if (outcome.roomCompleted()) {
                return "¡Correcto! Sala completada. La puerta se abre: entrás a la " + outcome.currentRoom().name()
                        + ". Tus intentos vuelven a " + Game.ATTEMPTS_PER_ROOM + ".";
            }
            return "¡Correcto! Pasás a la siguiente pregunta de la " + outcome.currentRoom().name() + ".";
        }
        String reveal = "Respuesta incorrecta. La opción correcta era " + outcome.correctOption().letter().name() + ". ";
        if (outcome.statusAfter() == GameStatus.LOST) {
            return reveal + "Te quedaste sin intentos. El laboratorio quedó bloqueado.";
        }
        return reveal + attemptsLeft(outcome.remainingAttempts());
    }

    String finalMessage(GameSnapshot snapshot) {
        return snapshot.status() == GameStatus.WON
                ? escapedMessage(snapshot.completedRoomsCount())
                : lockedMessage(snapshot.currentRoom());
    }

    private static String escapedMessage(int completedRooms) {
        return "¡Escapaste del laboratorio! Completaste las " + completedRooms + " salas.";
    }

    private static String lockedMessage(Room room) {
        return "El laboratorio quedó bloqueado en la " + room.name() + ".";
    }

    private static String attemptsLeft(int remaining) {
        return remaining == 1
                ? "Te queda 1 intento en esta sala."
                : "Te quedan " + remaining + " intentos en esta sala.";
    }
}
