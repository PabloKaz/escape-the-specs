package com.javasharks.escapethespecs.support;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Atajos HTTP para las pruebas de integración de la API. */
public final class ApiClient {

    public static final String GAMES = "/api/v1/games";

    private final MockMvc mvc;

    public ApiClient(MockMvc mvc) {
        this.mvc = mvc;
    }

    /** Inicia una partida y devuelve su identificador. */
    public String startGame() throws Exception {
        String body = mvc.perform(post(GAMES)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.read(body, "$.game.gameId");
    }

    public ResultActions answer(String gameId, String questionId, String option) throws Exception {
        return answerRaw(gameId, "{\"questionId\":\"" + questionId + "\",\"option\":\"" + option + "\"}");
    }

    public ResultActions answerRaw(String gameId, String json) throws Exception {
        return mvc.perform(post(GAMES + "/" + gameId + "/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    /** Responde la pregunta {@code number} (1–15) correcta o incorrectamente. */
    public ResultActions answer(String gameId, int number, boolean correct) throws Exception {
        String option = (correct ? QuestionKey.correct(number) : QuestionKey.wrong(number)).name();
        return answer(gameId, QuestionKey.id(number), option);
    }

    public ResultActions fetch(String path) throws Exception {
        return mvc.perform(get(path));
    }

    public ResultActions game(String gameId) throws Exception {
        return mvc.perform(get(GAMES + "/" + gameId));
    }

    public ResultActions currentQuestion(String gameId) throws Exception {
        return mvc.perform(get(GAMES + "/" + gameId + "/current-question"));
    }

    public ResultActions room(String gameId, Object roomNumber) throws Exception {
        return mvc.perform(get(GAMES + "/" + gameId + "/rooms/" + roomNumber));
    }

    public ResultActions result(String gameId) throws Exception {
        return mvc.perform(get(GAMES + "/" + gameId + "/result"));
    }

    public static String body(ResultActions actions) {
        return new String(actions.andReturn().getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
    }
}
