package com.javasharks.escapethespecs.service;

import com.javasharks.escapethespecs.exception.GameFinishedException;
import com.javasharks.escapethespecs.exception.GameNotFinishedException;
import com.javasharks.escapethespecs.exception.GameNotFoundException;
import com.javasharks.escapethespecs.exception.InvalidOptionException;
import com.javasharks.escapethespecs.model.AnswerOutcome;
import com.javasharks.escapethespecs.model.GameSnapshot;
import com.javasharks.escapethespecs.model.GameStatus;
import com.javasharks.escapethespecs.model.RoomStatus;
import com.javasharks.escapethespecs.repository.InMemoryGameRepository;
import com.javasharks.escapethespecs.support.QuestionKey;
import com.javasharks.escapethespecs.support.TestBank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameServiceTest {

    private final GameService service = new GameService(TestBank.bank(), new InMemoryGameRepository());

    private AnswerOutcome answer(UUID gameId, int questionNumber, boolean correct) {
        String option = (correct ? QuestionKey.correct(questionNumber) : QuestionKey.wrong(questionNumber)).name();
        return service.submitAnswer(gameId, QuestionKey.id(questionNumber), option);
    }

    private UUID lostGame() {
        UUID gameId = service.startGame().id();
        for (int i = 0; i < 3; i++) {
            answer(gameId, 1, false);
        }
        return gameId;
    }

    private UUID wonGame() {
        UUID gameId = service.startGame().id();
        for (int n = 1; n <= 15; n++) {
            answer(gameId, n, true);
        }
        return gameId;
    }

    @Test
    @DisplayName("SPEC-001.3: 100 partidas iniciadas tienen identificadores distintos")
    void gameIdsAreUnique() {
        List<UUID> ids = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            ids.add(service.startGame().id());
        }
        assertThat(ids).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("SPEC-016.1: tras una derrota, una partida nueva tiene otro identificador y el estado inicial")
    void newGameAfterLoss() {
        UUID lost = lostGame();

        GameSnapshot fresh = service.startGame();

        assertThat(fresh.id()).isNotEqualTo(lost);
        assertThat(fresh.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(fresh.currentRoom().number()).isEqualTo(1);
        assertThat(fresh.currentQuestion().number()).isEqualTo(1);
        assertThat(fresh.remainingAttempts()).isEqualTo(3);
    }

    @Test
    @DisplayName("SPEC-016.2: la partida perdida conserva su estado LOST y su progreso original")
    void lostGameKeepsItsState() {
        UUID lost = lostGame();
        GameSnapshot before = service.getGame(lost);

        service.startGame();

        assertThat(service.getGame(lost)).isEqualTo(before);
        assertThat(before.status()).isEqualTo(GameStatus.LOST);
    }

    @Test
    @DisplayName("SPEC-015.1: el resultado de una partida ganada es WON con 5 salas completadas")
    void finalResultWon() {
        UUID gameId = wonGame();

        GameSnapshot result = service.getFinalResult(gameId);

        assertThat(result.id()).isEqualTo(gameId);
        assertThat(result.status()).isEqualTo(GameStatus.WON);
        assertThat(result.completedRoomsCount()).isEqualTo(5);
    }

    @Test
    @DisplayName("SPEC-015.2: el resultado de una partida perdida en la sala 1 es LOST con 0 salas completadas")
    void finalResultLost() {
        GameSnapshot result = service.getFinalResult(lostGame());

        assertThat(result.status()).isEqualTo(GameStatus.LOST);
        assertThat(result.completedRoomsCount()).isZero();
    }

    @Test
    @DisplayName("SPEC-015.3: el resultado de una partida en curso se rechaza porque aún no terminó")
    void finalResultInProgressIsRejected() {
        UUID gameId = service.startGame().id();

        assertThatThrownBy(() -> service.getFinalResult(gameId)).isInstanceOf(GameNotFinishedException.class);
    }

    @Test
    @DisplayName("SPEC-003.3: pedir la pregunta actual de una partida terminada se rechaza")
    void currentQuestionOfFinishedGame() {
        UUID gameId = lostGame();

        assertThatThrownBy(() -> service.getCurrentQuestion(gameId)).isInstanceOf(GameFinishedException.class);
    }

    @Test
    @DisplayName("SPEC-012.1: una opción inválida se rechaza antes de tocar la partida y no consume intentos")
    void invalidOptionDoesNotConsumeAttempts() {
        UUID gameId = service.startGame().id();

        assertThatThrownBy(() -> service.submitAnswer(gameId, "Q01", "E")).isInstanceOf(InvalidOptionException.class);
        assertThat(service.getGame(gameId).remainingAttempts()).isEqualTo(3);
    }

    @Test
    @DisplayName("SPEC-012.4: \" b \" se procesa como la opción B")
    void normalizesOption() {
        UUID gameId = service.startGame().id();

        AnswerOutcome outcome = service.submitAnswer(gameId, "Q01", " b ");

        assertThat(outcome.correct()).isTrue();
    }

    @Test
    @DisplayName("SPEC-019.1: toda operación sobre una partida inexistente se rechaza")
    void unknownGame() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> service.getGame(unknown)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> service.getCurrentQuestion(unknown)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> service.submitAnswer(unknown, "Q01", "B")).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> service.getRoom(unknown, 1)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> service.getFinalResult(unknown)).isInstanceOf(GameNotFoundException.class);
    }

    @Test
    @DisplayName("SPEC-011.2: la sala actual se informa en curso")
    void roomOfGame() {
        UUID gameId = service.startGame().id();

        assertThat(service.getRoom(gameId, 1).status()).isEqualTo(RoomStatus.CURRENT);
    }

    @Test
    @DisplayName("SPEC-017.1: los errores de la partida A no afectan a la partida B")
    void gamesAreIndependent() {
        UUID a = service.startGame().id();
        UUID b = service.startGame().id();

        answer(a, 1, false);
        answer(a, 1, false);

        assertThat(service.getGame(a).remainingAttempts()).isEqualTo(1);
        GameSnapshot snapshotB = service.getGame(b);
        assertThat(snapshotB.remainingAttempts()).isEqualTo(3);
        assertThat(snapshotB.currentQuestion().id()).isEqualTo("Q01");
    }

    @Test
    @DisplayName("SPEC-017.2: con respuestas intercaladas, cada partida refleja solo las suyas")
    void interleavedAnswers() {
        UUID a = service.startGame().id();
        UUID b = service.startGame().id();
        for (int n = 1; n <= 3; n++) {
            answer(a, n, true);
        }

        answer(b, 1, false);
        answer(a, 4, true);
        answer(b, 1, true);
        answer(a, 5, false);

        GameSnapshot snapshotA = service.getGame(a);
        GameSnapshot snapshotB = service.getGame(b);
        assertThat(snapshotA.currentRoom().number()).isEqualTo(2);
        assertThat(snapshotA.completedQuestionIds()).containsExactly("Q01", "Q02", "Q03", "Q04");
        assertThat(snapshotA.remainingAttempts()).isEqualTo(2);
        assertThat(snapshotB.currentRoom().number()).isEqualTo(1);
        assertThat(snapshotB.completedQuestionIds()).containsExactly("Q01");
        assertThat(snapshotB.remainingAttempts()).isEqualTo(2);
    }

    @Test
    @DisplayName("SPEC-017.3: 10 respuestas incorrectas simultáneas procesan exactamente 3 errores y rechazan el resto")
    void concurrentAnswersOnOneGame() throws Exception {
        UUID gameId = service.startGame().id();
        int requests = 10;
        CountDownLatch start = new CountDownLatch(1);
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < requests; i++) {
            tasks.add(() -> {
                start.await();
                try {
                    answer(gameId, 1, false);
                    return true;
                } catch (GameFinishedException e) {
                    return false;
                }
            });
        }

        List<Boolean> processed = new ArrayList<>();
        ExecutorService executor = Executors.newFixedThreadPool(requests);
        try {
            List<Future<Boolean>> futures = new ArrayList<>();
            for (Callable<Boolean> task : tasks) {
                futures.add(executor.submit(task));
            }
            start.countDown();
            for (Future<Boolean> future : futures) {
                processed.add(future.get());
            }
        } finally {
            executor.shutdownNow();
        }

        assertThat(processed).filteredOn(Boolean::booleanValue).hasSize(3);
        assertThat(processed).filteredOn(ok -> !ok).hasSize(7);
        GameSnapshot snapshot = service.getGame(gameId);
        assertThat(snapshot.status()).isEqualTo(GameStatus.LOST);
        assertThat(snapshot.remainingAttempts()).isZero();
    }

    @Test
    @DisplayName("SC-004 y SC-005: 50 partidas completas en paralelo terminan en WON, con duración media < 1 s por operación")
    void fiftyParallelGames() throws Exception {
        int games = 50;
        AtomicLong operations = new AtomicLong();
        AtomicLong totalNanos = new AtomicLong();
        List<Callable<GameSnapshot>> tasks = new ArrayList<>();
        for (int g = 0; g < games; g++) {
            tasks.add(() -> {
                UUID gameId = timed(operations, totalNanos, () -> service.startGame().id());
                for (int n = 1; n <= 15; n++) {
                    int question = n;
                    timed(operations, totalNanos, () -> answer(gameId, question, true));
                }
                return timed(operations, totalNanos, () -> service.getFinalResult(gameId));
            });
        }

        List<GameSnapshot> results = new ArrayList<>();
        ExecutorService executor = Executors.newFixedThreadPool(16);
        try {
            for (Future<GameSnapshot> future : executor.invokeAll(tasks)) {
                results.add(future.get());
            }
        } finally {
            executor.shutdownNow();
        }

        assertThat(results).hasSize(games)
                .allSatisfy(result -> assertThat(result.status()).isEqualTo(GameStatus.WON))
                .extracting(GameSnapshot::id).doesNotHaveDuplicates();
        Duration average = Duration.ofNanos(totalNanos.get() / operations.get());
        System.out.printf("SC-005: %d operaciones, duración media %d µs%n", operations.get(), average.toNanos() / 1_000);
        assertThat(average).isLessThan(Duration.ofSeconds(1));
    }

    private static <T> T timed(AtomicLong operations, AtomicLong totalNanos, Callable<T> action) throws Exception {
        long start = System.nanoTime();
        T value = action.call();
        totalNanos.addAndGet(System.nanoTime() - start);
        operations.incrementAndGet();
        return value;
    }
}
