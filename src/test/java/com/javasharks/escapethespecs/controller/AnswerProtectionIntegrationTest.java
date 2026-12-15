package com.javasharks.escapethespecs.controller;

import com.javasharks.escapethespecs.support.ApiClient;
import com.javasharks.escapethespecs.support.QuestionKey;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Principio II de la constitución: la opción correcta de una pregunta pendiente nunca llega al
 * cliente (SPEC-018, RT-006.3).
 */
@SpringBootTest
@AutoConfigureMockMvc
class AnswerProtectionIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private ApiClient api;

    @BeforeEach
    void setUp() {
        api = new ApiClient(mvc);
    }

    @Test
    @DisplayName("SPEC-018.1: en las 15 preguntas, ni la pregunta actual, ni la sala, ni el progreso contienen la clave pendiente")
    void noPendingKeyIsExposed() throws Exception {
        String gameId = api.startGame();

        for (int n = 1; n <= 15; n++) {
            String questionId = QuestionKey.id(n);
            int roomNumber = QuestionKey.question(n).room();

            String question = ApiClient.body(api.currentQuestion(gameId).andExpect(status().isOk()));
            Map<String, Object> questionJson = JsonPath.read(question, "$");
            assertThat(questionJson).containsOnlyKeys(
                    "id", "number", "roomNumber", "roomName", "positionInRoom", "statement", "options");
            List<Map<String, Object>> options = JsonPath.read(question, "$.options");
            assertThat(options).allSatisfy(option -> assertThat(option).containsOnlyKeys("letter", "text"));

            String room = ApiClient.body(api.room(gameId, roomNumber).andExpect(status().isOk()));
            assertThat((Map<String, Object>) JsonPath.read(room, "$")).containsOnlyKeys("number", "name", "theme", "status");

            String game = ApiClient.body(api.game(gameId).andExpect(status().isOk()));
            assertThat(game).doesNotContain("correctLetter");
            Map<String, Object> lastAnswer = JsonPath.read(game, "$.lastAnswer");
            if (lastAnswer != null) {
                assertThat(lastAnswer.get("questionId"))
                        .as("lastAnswer solo puede revelar una pregunta ya respondida")
                        .isNotEqualTo(questionId);
            }

            api.answer(gameId, n, true).andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("SPEC-018.2: datos extra que afirman cuál es la correcta se ignoran; decide la clave del sistema")
    void clientClaimsAreIgnored() throws Exception {
        String gameId = api.startGame();

        api.answerRaw(gameId, """
                        {"questionId": "Q01", "option": "A", "correct": true,
                         "correctOption": "A", "correctLetter": "A", "isCorrect": true}
                        """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false))
                .andExpect(jsonPath("$.correctOption.letter").value("B"))
                .andExpect(jsonPath("$.remainingAttempts").value(2));
    }

    @Test
    @DisplayName("SPEC-018.3: la retroalimentación de Q01 revela solo la correcta de Q01, no la de Q02")
    void feedbackRevealsOnlyAnsweredQuestion() throws Exception {
        String gameId = api.startGame();

        String feedback = ApiClient.body(api.answer(gameId, "Q01", "B").andExpect(status().isOk()));

        assertThat(feedback).contains(QuestionKey.question(1).correctText());
        assertThat(feedback).doesNotContain(QuestionKey.question(2).correctText());
        assertThat((String) JsonPath.read(feedback, "$.correctOption.letter")).isEqualTo("B");
    }
}
