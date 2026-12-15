package com.javasharks.escapethespecs.model;

import com.javasharks.escapethespecs.exception.GameFinishedException;
import com.javasharks.escapethespecs.exception.QuestionNotCurrentException;
import com.javasharks.escapethespecs.exception.RoomLockedException;
import com.javasharks.escapethespecs.exception.RoomNotFoundException;
import com.javasharks.escapethespecs.support.QuestionKey;
import com.javasharks.escapethespecs.support.TestBank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static com.javasharks.escapethespecs.model.OptionLetter.A;
import static com.javasharks.escapethespecs.model.OptionLetter.B;
import static com.javasharks.escapethespecs.model.OptionLetter.C;
import static com.javasharks.escapethespecs.model.OptionLetter.D;
import static com.javasharks.escapethespecs.support.TestBank.answerCorrectlyUntil;
import static com.javasharks.escapethespecs.support.TestBank.answerWrong;
import static com.javasharks.escapethespecs.support.TestBank.newGame;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Reglas del juego en el agregado {@link Game}, sin Spring ni HTTP. */
class GameTest {

    @Nested
    @DisplayName("Historia 1: jugar una pregunta")
    class PlayOneQuestion {

        @Test
        @DisplayName("SPEC-001.1: una partida nueva está IN_PROGRESS en la sala 1, pregunta 1, con 3 intentos")
        void startsInFirstRoomWithThreeAttempts() {
            GameSnapshot snapshot = newGame().snapshot();

            assertThat(snapshot.id()).isNotNull();
            assertThat(snapshot.status()).isEqualTo(GameStatus.IN_PROGRESS);
            assertThat(snapshot.currentRoom().number()).isEqualTo(1);
            assertThat(snapshot.currentQuestion().number()).isEqualTo(1);
            assertThat(snapshot.remainingAttempts()).isEqualTo(3);
            assertThat(snapshot.completedQuestionIds()).isEmpty();
            assertThat(snapshot.completedRoomsCount()).isZero();
            assertThat(snapshot.lastAnswer()).isNull();
        }

        @Test
        @DisplayName("SPEC-003.1: la pregunta actual de una partida nueva es Q01 de la Constitution Room, posición 1, con opciones A–D")
        void currentQuestionOfNewGameIsQ01() {
            Question question = newGame().currentQuestion();

            assertThat(question.id()).isEqualTo("Q01");
            assertThat(question.roomNumber()).isEqualTo(1);
            assertThat(question.positionInRoom()).isEqualTo(1);
            assertThat(question.statement()).isEqualTo(QuestionKey.question(1).statement());
            assertThat(question.options()).extracting(Option::letter).containsExactly(A, B, C, D);
        }

        @Test
        @DisplayName("SPEC-003.2: tras acertar las preguntas 1 a 4, la pregunta actual es la 5 (sala 2, posición 2)")
        void currentQuestionAfterFourCorrectAnswers() {
            Game game = newGame();
            answerCorrectlyUntil(game, 5);

            Question question = game.currentQuestion();
            assertThat(question.number()).isEqualTo(5);
            assertThat(question.roomNumber()).isEqualTo(2);
            assertThat(question.positionInRoom()).isEqualTo(2);
        }

        @Test
        @DisplayName("SPEC-004.1: responder B en la pregunta 1 es acierto, revela B, conserva 3 intentos y avanza a la pregunta 2")
        void correctAnswerAdvances() {
            Game game = newGame();

            AnswerOutcome outcome = game.answer("Q01", B);

            assertThat(outcome.correct()).isTrue();
            assertThat(outcome.correctOption().letter()).isEqualTo(B);
            assertThat(outcome.remainingAttempts()).isEqualTo(3);
            assertThat(outcome.currentQuestionId()).isEqualTo("Q02");
            assertThat(game.currentQuestion().number()).isEqualTo(2);
        }

        @Test
        @DisplayName("SPEC-004.2: acertar la pregunta 2 con 2 intentos conserva 2 intentos y la marca como completada")
        void correctAnswerKeepsAttempts() {
            Game game = newGame();
            game.answer("Q01", B);
            game.answer("Q02", A);

            AnswerOutcome outcome = game.answer("Q02", C);

            assertThat(outcome.correct()).isTrue();
            assertThat(outcome.remainingAttempts()).isEqualTo(2);
            assertThat(game.snapshot().completedQuestionIds()).containsExactly("Q01", "Q02");
        }

        @Test
        @DisplayName("SPEC-006.1: responder A en la pregunta 1 es error, revela B, deja 2 intentos y no avanza")
        void wrongAnswerConsumesAttempt() {
            Game game = newGame();

            AnswerOutcome outcome = game.answer("Q01", A);

            assertThat(outcome.correct()).isFalse();
            assertThat(outcome.selectedLetter()).isEqualTo(A);
            assertThat(outcome.correctOption().letter()).isEqualTo(B);
            assertThat(outcome.remainingAttempts()).isEqualTo(2);
            assertThat(outcome.statusAfter()).isEqualTo(GameStatus.IN_PROGRESS);
            assertThat(outcome.currentQuestionId()).isEqualTo("Q01");
            assertThat(game.snapshot().completedQuestionIds()).isEmpty();
        }

        @Test
        @DisplayName("SPEC-006.2: después del error, responder B es acierto y conserva 2 intentos")
        void correctAfterWrongKeepsRemainingAttempts() {
            Game game = newGame();
            game.answer("Q01", A);

            AnswerOutcome outcome = game.answer("Q01", B);

            assertThat(outcome.correct()).isTrue();
            assertThat(outcome.remainingAttempts()).isEqualTo(2);
        }

        @Test
        @DisplayName("SPEC-014.3: la última respuesta queda registrada con la clave ya revelada")
        void lastAnswerIsRecorded() {
            Game game = newGame();
            answerCorrectlyUntil(game, 3);
            game.answer("Q03", A);

            AnswerOutcome last = game.snapshot().lastAnswer();
            assertThat(last.questionId()).isEqualTo("Q03");
            assertThat(last.correct()).isFalse();
            assertThat(last.correctOption().letter()).isEqualTo(D);
        }
    }

    @Nested
    @DisplayName("Historia 2: atravesar las cinco salas y escapar")
    class EscapeTheLab {

        @Test
        @DisplayName("SPEC-005.1: acertar la pregunta 3 con 1 intento completa la sala 1, pasa a la sala 2, pregunta 4, con 3 intentos")
        void completingRoomUnlocksNextAndResetsAttempts() {
            Game game = newGame();
            game.answer("Q01", A);
            game.answer("Q01", B);
            game.answer("Q02", C);
            game.answer("Q03", A);
            assertThat(game.snapshot().remainingAttempts()).isEqualTo(1);

            AnswerOutcome outcome = game.answer("Q03", D);

            assertThat(outcome.roomCompleted()).isTrue();
            assertThat(outcome.currentRoom().number()).isEqualTo(2);
            assertThat(outcome.currentQuestionId()).isEqualTo("Q04");
            assertThat(outcome.remainingAttempts()).isEqualTo(3);
            assertThat(game.roomStatus(1)).isEqualTo(RoomStatus.COMPLETED);
            assertThat(game.snapshot().completedRoomsCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("SPEC-005.2: después de completar la sala 2 hay 2 salas completadas y la sala actual es la 3")
        void progressAfterSecondRoom() {
            Game game = newGame();
            answerCorrectlyUntil(game, 7);

            GameSnapshot snapshot = game.snapshot();
            assertThat(snapshot.completedRoomsCount()).isEqualTo(2);
            assertThat(snapshot.currentRoom().number()).isEqualTo(3);
        }

        @Test
        @DisplayName("SPEC-007.1: P1 bien, P2 mal, P2 bien, P3 bien deja 3, 2, 2 y 3 intentos (ejemplo de RF-005)")
        void attemptsAreSharedWithinRoom() {
            Game game = newGame();

            List<Integer> attempts = List.of(
                    game.answer("Q01", B).remainingAttempts(),
                    game.answer("Q02", A).remainingAttempts(),
                    game.answer("Q02", C).remainingAttempts(),
                    game.answer("Q03", D).remainingAttempts());

            assertThat(attempts).containsExactly(3, 2, 2, 3);
            assertThat(game.snapshot().currentRoom().number()).isEqualTo(2);
        }

        @Test
        @DisplayName("SPEC-007.2: un error en P1 y otro en P2 dejan 1 intento estando en P2")
        void errorsInDifferentQuestionsShareAttempts() {
            Game game = newGame();
            game.answer("Q01", A);
            game.answer("Q01", B);
            game.answer("Q02", A);

            GameSnapshot snapshot = game.snapshot();
            assertThat(snapshot.currentQuestion().id()).isEqualTo("Q02");
            assertThat(snapshot.remainingAttempts()).isEqualTo(1);
        }

        @Test
        @DisplayName("SPEC-009.1: acertar la pregunta 15 (D) termina la partida en WON")
        void answeringLastQuestionWins() {
            Game game = newGame();
            answerCorrectlyUntil(game, 15);

            AnswerOutcome outcome = game.answer("Q15", D);

            assertThat(outcome.correct()).isTrue();
            assertThat(outcome.statusAfter()).isEqualTo(GameStatus.WON);
            assertThat(outcome.roomCompleted()).isTrue();
            assertThat(outcome.currentQuestionId()).isNull();
        }

        @Test
        @DisplayName("SPEC-009.2: una partida ganada tiene 15 preguntas y 5 salas completadas")
        void wonGameProgress() {
            Game game = newGame();
            answerCorrectlyUntil(game, 16);

            GameSnapshot snapshot = game.snapshot();
            assertThat(snapshot.status()).isEqualTo(GameStatus.WON);
            assertThat(snapshot.completedQuestionIds()).hasSize(15);
            assertThat(snapshot.completedRoomsCount()).isEqualTo(5);
            assertThat(snapshot.currentQuestion()).isNull();
            assertThat(game.roomStatus(5)).isEqualTo(RoomStatus.COMPLETED);
        }
    }

    @Nested
    @DisplayName("Historia 3: perder")
    class LoseTheGame {

        @Test
        @DisplayName("SPEC-008.1: un error con 1 intento deja 0 intentos y la partida en LOST, revelando la correcta")
        void lastAttemptLost() {
            Game game = newGame();
            answerWrong(game, 2);

            AnswerOutcome outcome = game.answer("Q01", C);

            assertThat(outcome.correct()).isFalse();
            assertThat(outcome.correctOption().letter()).isEqualTo(B);
            assertThat(outcome.remainingAttempts()).isZero();
            assertThat(outcome.statusAfter()).isEqualTo(GameStatus.LOST);
            assertThat(outcome.currentQuestionId()).isNull();
        }

        @Test
        @DisplayName("SPEC-008.2: perder en la sala 3 deja la partida LOST en la sala 3 con 2 salas completadas")
        void lostInThirdRoom() {
            Game game = newGame();
            answerCorrectlyUntil(game, 7);
            answerWrong(game, 3);

            GameSnapshot snapshot = game.snapshot();
            assertThat(snapshot.status()).isEqualTo(GameStatus.LOST);
            assertThat(snapshot.currentRoom().number()).isEqualTo(3);
            assertThat(snapshot.completedRoomsCount()).isEqualTo(2);
            assertThat(game.roomStatus(3)).isEqualTo(RoomStatus.CURRENT);
        }

        @Test
        @DisplayName("SPEC-010.1: una partida LOST rechaza respuestas y su progreso no cambia")
        void lostGameRejectsAnswers() {
            Game game = newGame();
            answerWrong(game, 3);
            GameSnapshot before = game.snapshot();

            assertThatThrownBy(() -> game.answer("Q01", B))
                    .isInstanceOf(GameFinishedException.class)
                    .hasMessageContaining("terminó");
            assertThat(game.snapshot()).isEqualTo(before);
        }

        @Test
        @DisplayName("SPEC-010.2: una partida WON rechaza respuestas y sigue en WON")
        void wonGameRejectsAnswers() {
            Game game = newGame();
            answerCorrectlyUntil(game, 16);

            assertThatThrownBy(() -> game.answer("Q15", D))
                    .isInstanceOfSatisfying(GameFinishedException.class,
                            e -> assertThat(e.getStatus()).isEqualTo(GameStatus.WON));
            assertThat(game.status()).isEqualTo(GameStatus.WON);
        }

        @Test
        @DisplayName("SPEC-003.3: una partida terminada no presenta pregunta actual")
        void finishedGameHasNoCurrentQuestion() {
            Game game = newGame();
            answerWrong(game, 3);

            assertThatThrownBy(game::currentQuestion).isInstanceOf(GameFinishedException.class);
            assertThat(game.snapshot().currentQuestion()).isNull();
        }
    }

    @Nested
    @DisplayName("Historia 5: integridad")
    class Integrity {

        @Test
        @DisplayName("SPEC-011.1: en la sala 1, las salas 2 a 5 están bloqueadas y no son accesibles")
        void lockedRoomsAreNotAccessible() {
            Game game = newGame();

            assertThat(game.roomStatus(3)).isEqualTo(RoomStatus.LOCKED);
            assertThatThrownBy(() -> game.accessRoom(3))
                    .isInstanceOf(RoomLockedException.class)
                    .hasMessageContaining("bloqueada");
            assertThat(List.of(2, 3, 4, 5)).allSatisfy(n -> assertThat(game.roomStatus(n)).isEqualTo(RoomStatus.LOCKED));
        }

        @Test
        @DisplayName("SPEC-011.2: en la sala 2, la sala 1 está completada y la 2 en curso")
        void completedAndCurrentRooms() {
            Game game = newGame();
            answerCorrectlyUntil(game, 4);

            assertThat(game.accessRoom(1).status()).isEqualTo(RoomStatus.COMPLETED);
            assertThat(game.accessRoom(2).status()).isEqualTo(RoomStatus.CURRENT);
            assertThat(game.accessRoom(2).room().name()).isEqualTo("Specification Room");
        }

        @ParameterizedTest(name = "sala {0}")
        @ValueSource(ints = {0, 6, -1, 99})
        @DisplayName("SPEC-011.3: una sala fuera del rango 1–5 no existe")
        void roomOutOfRange(int roomNumber) {
            Game game = newGame();

            assertThatThrownBy(() -> game.accessRoom(roomNumber))
                    .isInstanceOf(RoomNotFoundException.class)
                    .hasMessageContaining("no existe");
        }

        @Test
        @DisplayName("SPEC-012.2: responder la pregunta 1 estando en la 2 se rechaza y el progreso no cambia")
        void answeringPreviousQuestionIsRejected() {
            Game game = newGame();
            game.answer("Q01", B);
            GameSnapshot before = game.snapshot();

            assertThatThrownBy(() -> game.answer("Q01", B))
                    .isInstanceOfSatisfying(QuestionNotCurrentException.class,
                            e -> assertThat(e.getCurrentQuestionId()).isEqualTo("Q02"));
            assertThat(game.snapshot()).isEqualTo(before);
        }

        @Test
        @DisplayName("SPEC-012.3: responder la pregunta 7 (sala bloqueada) estando en la 1 se rechaza y los intentos no cambian")
        void answeringLockedRoomQuestionIsRejected() {
            Game game = newGame();

            assertThatThrownBy(() -> game.answer("Q07", B)).isInstanceOf(QuestionNotCurrentException.class);
            assertThat(game.snapshot().remainingAttempts()).isEqualTo(3);
            assertThat(game.snapshot().currentQuestion().id()).isEqualTo("Q01");
        }

        @Test
        @DisplayName("SPEC-002: una partida necesita al menos una sala")
        void requiresRooms() {
            assertThatThrownBy(() -> Game.start(List.of())).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    @DisplayName("SPEC-018.3: la opción revelada corresponde a la pregunta respondida, no a la siguiente")
    void revealedOptionBelongsToAnsweredQuestion() {
        Game game = newGame();

        AnswerOutcome outcome = game.answer("Q01", A);

        assertThat(outcome.correctOption()).isEqualTo(TestBank.rooms().get(0).question(1).correctOption());
    }
}
