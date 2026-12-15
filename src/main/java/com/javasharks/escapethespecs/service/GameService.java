package com.javasharks.escapethespecs.service;

import com.javasharks.escapethespecs.exception.GameFinishedException;
import com.javasharks.escapethespecs.exception.GameNotFinishedException;
import com.javasharks.escapethespecs.exception.GameNotFoundException;
import com.javasharks.escapethespecs.model.AnswerOutcome;
import com.javasharks.escapethespecs.model.Game;
import com.javasharks.escapethespecs.model.GameSnapshot;
import com.javasharks.escapethespecs.model.OptionLetter;
import com.javasharks.escapethespecs.model.RoomAccess;
import com.javasharks.escapethespecs.repository.GameRepository;
import com.javasharks.escapethespecs.repository.QuestionBank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Casos de uso del juego. Coordina el banco de preguntas, el repositorio y el agregado
 * {@link Game}, que contiene las reglas.
 *
 * <p>Los logs registran identificadores y estados, nunca la opción elegida ni la correcta
 * (constitución, principio II): con ambas se podría reconstruir la clave.
 */
@Service
public class GameService {

    private static final Logger log = LoggerFactory.getLogger(GameService.class);

    private final QuestionBank questionBank;
    private final GameRepository gameRepository;

    public GameService(QuestionBank questionBank, GameRepository gameRepository) {
        this.questionBank = questionBank;
        this.gameRepository = gameRepository;
    }

    /** Inicia una partida nueva e independiente de las anteriores (SPEC-001, SPEC-016). */
    public GameSnapshot startGame() {
        Game game = gameRepository.save(Game.start(questionBank.rooms()));
        log.info("Partida {} iniciada", game.id());
        return game.snapshot();
    }

    /** Estado y progreso de una partida (SPEC-014). */
    public GameSnapshot getGame(UUID gameId) {
        return findGame(gameId).snapshot();
    }

    /**
     * Pregunta actual de una partida en curso, con la sala a la que pertenece (SPEC-003).
     *
     * @throws GameFinishedException si la partida terminó (SPEC-003.3)
     */
    public GameSnapshot getCurrentQuestion(UUID gameId) {
        GameSnapshot snapshot = findGame(gameId).snapshot();
        if (snapshot.status().isFinished()) {
            throw new GameFinishedException(gameId, snapshot.status());
        }
        return snapshot;
    }

    /**
     * Procesa la respuesta del jugador (SPEC-004 a SPEC-010, SPEC-012). Una opción con formato
     * inválido se rechaza antes de tocar la partida, por lo que no consume intentos (CLR-001).
     */
    public AnswerOutcome submitAnswer(UUID gameId, String questionId, String rawOption) {
        Game game = findGame(gameId);
        OptionLetter option = OptionLetter.parse(rawOption);
        AnswerOutcome outcome = game.answer(questionId == null ? null : questionId.trim(), option);
        log.info("Partida {}: respuesta a {} procesada; estado {}, intentos restantes {}",
                gameId, outcome.questionId(), outcome.statusAfter(), outcome.remainingAttempts());
        return outcome;
    }

    /** Sala accesible de la partida con su estado (SPEC-011). */
    public RoomAccess getRoom(UUID gameId, int roomNumber) {
        return findGame(gameId).accessRoom(roomNumber);
    }

    /**
     * Resultado de una partida terminada (SPEC-015).
     *
     * @throws GameNotFinishedException si la partida sigue en curso (CLR-007)
     */
    public GameSnapshot getFinalResult(UUID gameId) {
        GameSnapshot snapshot = findGame(gameId).snapshot();
        if (!snapshot.status().isFinished()) {
            throw new GameNotFinishedException(gameId);
        }
        return snapshot;
    }

    private Game findGame(UUID gameId) {
        return gameRepository.findById(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
    }
}
