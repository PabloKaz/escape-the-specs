package com.javasharks.escapethespecs.support;

import com.javasharks.escapethespecs.model.Game;
import com.javasharks.escapethespecs.model.Room;
import com.javasharks.escapethespecs.repository.QuestionBank;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/** Banco de producción cargado una vez, para las pruebas que no levantan Spring. */
public final class TestBank {

    private static final QuestionBank BANK = new QuestionBank(JsonMapper.builder().build());

    private TestBank() {
    }

    public static QuestionBank bank() {
        return BANK;
    }

    public static List<Room> rooms() {
        return BANK.rooms();
    }

    /** Partida nueva con el banco real. */
    public static Game newGame() {
        return Game.start(rooms());
    }

    /** Responde correctamente desde la pregunta actual hasta la indicada (exclusiva). */
    public static void answerCorrectlyUntil(Game game, int questionNumberExclusive) {
        int current = game.currentQuestion().number();
        for (int n = current; n < questionNumberExclusive; n++) {
            game.answer(QuestionKey.id(n), QuestionKey.correct(n));
        }
    }

    /** Responde mal la pregunta actual tantas veces como se indique. */
    public static void answerWrong(Game game, int times) {
        for (int i = 0; i < times; i++) {
            int n = game.currentQuestion().number();
            game.answer(QuestionKey.id(n), QuestionKey.wrong(n));
        }
    }
}
