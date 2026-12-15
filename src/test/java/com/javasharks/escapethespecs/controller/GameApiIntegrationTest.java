package com.javasharks.escapethespecs.controller;

import com.javasharks.escapethespecs.support.ApiClient;
import com.javasharks.escapethespecs.support.QuestionKey;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Contrato HTTP de la API (contracts/rest-api.md) contra la aplicación completa. */
@SpringBootTest
@AutoConfigureMockMvc
class GameApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private ApiClient api;

    @BeforeEach
    void setUp() {
        api = new ApiClient(mvc);
    }

    private String gameAt(int questionNumber) throws Exception {
        String gameId = api.startGame();
        for (int n = 1; n < questionNumber; n++) {
            api.answer(gameId, n, true).andExpect(status().isOk());
        }
        return gameId;
    }

    private String lostGame() throws Exception {
        String gameId = api.startGame();
        for (int i = 0; i < 3; i++) {
            api.answer(gameId, 1, false).andExpect(status().isOk());
        }
        return gameId;
    }

    private static void expectProblem(ResultActions actions, int httpStatus, String code) throws Exception {
        actions.andExpect(status().is(httpStatus))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.status").value(httpStatus))
                .andExpect(jsonPath("$.type").value("urn:escape-the-specs:problem:" + code.toLowerCase().replace('_', '-')))
                .andExpect(jsonPath("$.title").isNotEmpty())
                .andExpect(jsonPath("$.detail").isNotEmpty())
                .andExpect(jsonPath("$.instance").isNotEmpty());
    }

    @Nested
    @DisplayName("Historia 1: jugar una pregunta")
    class PlayOneQuestion {

        @Test
        @DisplayName("SPEC-001.1: POST /games responde 201 con Location, IN_PROGRESS, sala 1, pregunta 1 y 3 intentos")
        void startGame() throws Exception {
            mvc.perform(post(ApiClient.GAMES))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", matchesPattern(".*/api/v1/games/[0-9a-f-]{36}$")))
                    .andExpect(jsonPath("$.game.gameId").isNotEmpty())
                    .andExpect(jsonPath("$.game.status").value("IN_PROGRESS"))
                    .andExpect(jsonPath("$.game.currentRoom.number").value(1))
                    .andExpect(jsonPath("$.game.currentRoom.name").value("Constitution Room"))
                    .andExpect(jsonPath("$.game.currentQuestionNumber").value(1))
                    .andExpect(jsonPath("$.game.remainingAttempts").value(3))
                    .andExpect(jsonPath("$.game.message").value(containsString("Constitution Room")))
                    .andExpect(jsonPath("$.currentQuestion.id").value("Q01"));
        }

        @Test
        @DisplayName("SPEC-001.2: el progreso de una partida nueva muestra 0 preguntas y 0 salas completadas")
        void newGameProgress() throws Exception {
            String gameId = api.startGame();

            api.game(gameId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId))
                    .andExpect(jsonPath("$.completedQuestionsCount").value(0))
                    .andExpect(jsonPath("$.completedQuestionIds", hasSize(0)))
                    .andExpect(jsonPath("$.completedRoomsCount").value(0))
                    .andExpect(jsonPath("$.lastAnswer").value(nullValue()));
        }

        @Test
        @DisplayName("SPEC-003.1: la pregunta actual es Q01 de la Constitution Room con enunciado y opciones A–D")
        void currentQuestion() throws Exception {
            String gameId = api.startGame();

            api.currentQuestion(gameId)
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value("Q01"))
                    .andExpect(jsonPath("$.number").value(1))
                    .andExpect(jsonPath("$.roomNumber").value(1))
                    .andExpect(jsonPath("$.roomName").value("Constitution Room"))
                    .andExpect(jsonPath("$.positionInRoom").value(1))
                    .andExpect(jsonPath("$.statement").value(QuestionKey.question(1).statement()))
                    .andExpect(jsonPath("$.options", hasSize(4)))
                    .andExpect(jsonPath("$.options[*].letter").value(org.hamcrest.Matchers.contains("A", "B", "C", "D")));
        }

        @Test
        @DisplayName("SPEC-003.2: tras acertar las preguntas 1 a 4, la pregunta actual es Q05 (sala 2, posición 2)")
        void currentQuestionAfterFourAnswers() throws Exception {
            String gameId = gameAt(5);

            api.currentQuestion(gameId)
                    .andExpect(jsonPath("$.id").value("Q05"))
                    .andExpect(jsonPath("$.roomNumber").value(2))
                    .andExpect(jsonPath("$.positionInRoom").value(2));
        }

        @Test
        @DisplayName("SPEC-013.1: la retroalimentación incluye resultado, correcta con letra y texto, intentos, estado, sala y pregunta actual")
        void feedbackHasAllFields() throws Exception {
            String gameId = api.startGame();

            api.answer(gameId, "Q01", "A")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId))
                    .andExpect(jsonPath("$.questionId").value("Q01"))
                    .andExpect(jsonPath("$.selectedOption").value("A"))
                    .andExpect(jsonPath("$.correct").value(false))
                    .andExpect(jsonPath("$.correctOption.letter").value("B"))
                    .andExpect(jsonPath("$.correctOption.text").value(QuestionKey.question(1).correctText()))
                    .andExpect(jsonPath("$.remainingAttempts").value(2))
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                    .andExpect(jsonPath("$.currentRoomNumber").value(1))
                    .andExpect(jsonPath("$.currentQuestionId").value("Q01"))
                    .andExpect(jsonPath("$.roomCompleted").value(false))
                    .andExpect(jsonPath("$.message").value(
                            "Respuesta incorrecta. La opción correcta era B. Te quedan 2 intentos en esta sala."));
        }

        @Test
        @DisplayName("SPEC-004.1: responder B en Q01 es acierto, conserva 3 intentos y avanza a Q02")
        void correctAnswer() throws Exception {
            String gameId = api.startGame();

            api.answer(gameId, "Q01", "B")
                    .andExpect(jsonPath("$.correct").value(true))
                    .andExpect(jsonPath("$.correctOption.letter").value("B"))
                    .andExpect(jsonPath("$.remainingAttempts").value(3))
                    .andExpect(jsonPath("$.currentQuestionId").value("Q02"))
                    .andExpect(jsonPath("$.message").value(containsString("¡Correcto!")));
        }
    }

    @Nested
    @DisplayName("Historia 2: escapar")
    class Escape {

        @Test
        @DisplayName("SPEC-013.2: al completar una sala la retroalimentación ya muestra la sala nueva y 3 intentos")
        void roomCompletionFeedback() throws Exception {
            String gameId = api.startGame();
            api.answer(gameId, 1, false);
            api.answer(gameId, 1, true);
            api.answer(gameId, 2, true);

            api.answer(gameId, 3, true)
                    .andExpect(jsonPath("$.roomCompleted").value(true))
                    .andExpect(jsonPath("$.currentRoomNumber").value(2))
                    .andExpect(jsonPath("$.currentQuestionId").value("Q04"))
                    .andExpect(jsonPath("$.remainingAttempts").value(3))
                    .andExpect(jsonPath("$.completedRoomsCount").value(1))
                    .andExpect(jsonPath("$.message").value(containsString("entrás a la Specification Room")));
        }

        @Test
        @DisplayName("SPEC-009.1 y SC-001: una partida perfecta termina en WON con 17 interacciones")
        void perfectGame() throws Exception {
            int interactions = 0;
            String gameId = api.startGame();
            interactions++;
            ResultActions last = null;
            for (int n = 1; n <= 15; n++) {
                last = api.answer(gameId, n, true).andExpect(status().isOk());
                interactions++;
            }
            last.andExpect(jsonPath("$.status").value("WON"))
                    .andExpect(jsonPath("$.currentQuestionId").value(nullValue()))
                    .andExpect(jsonPath("$.message").value(containsString("Escapaste del laboratorio")));

            api.result(gameId).andExpect(status().isOk()).andExpect(jsonPath("$.result").value("WON"));
            interactions++;
            assertThat(interactions).isLessThanOrEqualTo(17);
        }

        @Test
        @DisplayName("SPEC-009.2: el progreso de una partida ganada muestra 15 preguntas y 5 salas completadas")
        void wonProgress() throws Exception {
            String gameId = gameAt(16);

            api.game(gameId)
                    .andExpect(jsonPath("$.status").value("WON"))
                    .andExpect(jsonPath("$.completedQuestionsCount").value(15))
                    .andExpect(jsonPath("$.completedRoomsCount").value(5))
                    .andExpect(jsonPath("$.currentQuestionId").value(nullValue()))
                    .andExpect(jsonPath("$.currentRoom.number").value(5));
        }
    }

    @Nested
    @DisplayName("Historia 3: perder")
    class Lose {

        @Test
        @DisplayName("SPEC-008.1: el tercer error deja 0 intentos, LOST y un mensaje de laboratorio bloqueado")
        void losingFeedback() throws Exception {
            String gameId = api.startGame();
            api.answer(gameId, 1, false);
            api.answer(gameId, 1, false);

            api.answer(gameId, 1, false)
                    .andExpect(jsonPath("$.correct").value(false))
                    .andExpect(jsonPath("$.correctOption.letter").value("B"))
                    .andExpect(jsonPath("$.remainingAttempts").value(0))
                    .andExpect(jsonPath("$.status").value("LOST"))
                    .andExpect(jsonPath("$.currentQuestionId").value(nullValue()))
                    .andExpect(jsonPath("$.message").value(containsString("laboratorio quedó bloqueado")));
        }

        @Test
        @DisplayName("SPEC-010.1: responder en una partida LOST devuelve 409 GAME_FINISHED y el progreso no cambia")
        void answerAfterLoss() throws Exception {
            String gameId = lostGame();
            String before = ApiClient.body(api.game(gameId));

            ResultActions rejected = api.answer(gameId, "Q01", "B");

            expectProblem(rejected, 409, "GAME_FINISHED");
            rejected.andExpect(jsonPath("$.gameStatus").value("LOST"));
            assertThat(ApiClient.body(api.game(gameId))).isEqualTo(before);
        }

        @Test
        @DisplayName("SPEC-010.2: responder en una partida WON devuelve 409 GAME_FINISHED y sigue en WON")
        void answerAfterWin() throws Exception {
            String gameId = gameAt(16);

            expectProblem(api.answer(gameId, "Q15", "D"), 409, "GAME_FINISHED");
            api.game(gameId).andExpect(jsonPath("$.status").value("WON"));
        }

        @Test
        @DisplayName("SPEC-003.3: la pregunta actual de una partida terminada devuelve 409 GAME_FINISHED con el estado final")
        void currentQuestionOfFinishedGame() throws Exception {
            String gameId = lostGame();

            ResultActions rejected = api.currentQuestion(gameId);
            expectProblem(rejected, 409, "GAME_FINISHED");
            rejected.andExpect(jsonPath("$.gameStatus").value("LOST"));
        }

        @Test
        @DisplayName("SPEC-008.2: perder en la sala 3 deja LOST, sala 3 y 2 salas completadas")
        void lostInRoomThree() throws Exception {
            String gameId = gameAt(7);
            for (int i = 0; i < 3; i++) {
                api.answer(gameId, 7, false);
            }

            api.game(gameId)
                    .andExpect(jsonPath("$.status").value("LOST"))
                    .andExpect(jsonPath("$.currentRoom.number").value(3))
                    .andExpect(jsonPath("$.completedRoomsCount").value(2))
                    .andExpect(jsonPath("$.message").value("El laboratorio quedó bloqueado en la Clarification Room."));
        }

        @Test
        @DisplayName("SPEC-016.1: después de perder, POST /games crea otra partida con estado inicial")
        void newGameAfterLoss() throws Exception {
            String lost = lostGame();

            String fresh = api.startGame();

            assertThat(fresh).isNotEqualTo(lost);
            api.game(fresh).andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                    .andExpect(jsonPath("$.remainingAttempts").value(3));
            api.game(lost).andExpect(jsonPath("$.status").value("LOST"));
        }
    }

    @Nested
    @DisplayName("Historia 4: progreso y resultado")
    class Progress {

        @Test
        @DisplayName("SPEC-014.1: con P1 y P2 correctas y un error en P3, el progreso muestra sala 1, pregunta 3, [Q01, Q02] y 2 intentos")
        void progressFields() throws Exception {
            String gameId = gameAt(3);
            api.answer(gameId, 3, false);

            api.game(gameId)
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                    .andExpect(jsonPath("$.currentRoom.number").value(1))
                    .andExpect(jsonPath("$.currentQuestionNumber").value(3))
                    .andExpect(jsonPath("$.positionInRoom").value(3))
                    .andExpect(jsonPath("$.completedQuestionIds").value(org.hamcrest.Matchers.contains("Q01", "Q02")))
                    .andExpect(jsonPath("$.completedQuestionsCount").value(2))
                    .andExpect(jsonPath("$.completedRoomsCount").value(0))
                    .andExpect(jsonPath("$.remainingAttempts").value(2))
                    .andExpect(jsonPath("$.message").value(containsString("Te quedan 2 intentos")));
        }

        @Test
        @DisplayName("SPEC-014.2: después de cada una de 5 respuestas, el progreso coincide con la retroalimentación")
        void progressMatchesFeedback() throws Exception {
            String gameId = api.startGame();
            int[][] sequence = {{1, 1}, {2, 0}, {2, 1}, {3, 1}, {4, 0}};

            for (int[] step : sequence) {
                String feedback = ApiClient.body(api.answer(gameId, step[0], step[1] == 1));
                String progress = ApiClient.body(api.game(gameId));

                Map<String, Object> f = JsonPath.read(feedback, "$");
                assertThat((Object) JsonPath.read(progress, "$.status")).isEqualTo(f.get("status"));
                assertThat((Object) JsonPath.read(progress, "$.remainingAttempts")).isEqualTo(f.get("remainingAttempts"));
                assertThat((Object) JsonPath.read(progress, "$.currentRoom.number")).isEqualTo(f.get("currentRoomNumber"));
                assertThat((Object) JsonPath.read(progress, "$.currentQuestionId")).isEqualTo(f.get("currentQuestionId"));
                assertThat((Object) JsonPath.read(progress, "$.completedRoomsCount")).isEqualTo(f.get("completedRoomsCount"));
                assertThat((Object) JsonPath.read(progress, "$.lastAnswer.questionId")).isEqualTo(f.get("questionId"));
                assertThat((Object) JsonPath.read(progress, "$.lastAnswer.correct")).isEqualTo(f.get("correct"));
            }
        }

        @Test
        @DisplayName("SPEC-014.3: tras un error en P3, lastAnswer indica error y la correcta D ya revelada")
        void lastAnswer() throws Exception {
            String gameId = gameAt(3);
            api.answer(gameId, "Q03", "A");

            api.game(gameId)
                    .andExpect(jsonPath("$.lastAnswer.questionId").value("Q03"))
                    .andExpect(jsonPath("$.lastAnswer.selectedOption").value("A"))
                    .andExpect(jsonPath("$.lastAnswer.correct").value(false))
                    .andExpect(jsonPath("$.lastAnswer.correctOption.letter").value("D"));
        }

        @Test
        @DisplayName("SPEC-015.1: el resultado de una partida ganada es WON con 5 salas")
        void resultWon() throws Exception {
            String gameId = gameAt(16);

            api.result(gameId).andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId))
                    .andExpect(jsonPath("$.result").value("WON"))
                    .andExpect(jsonPath("$.completedRoomsCount").value(5))
                    .andExpect(jsonPath("$.message").value(containsString("Escapaste")));
        }

        @Test
        @DisplayName("SPEC-015.2: el resultado de una partida perdida en la sala 1 es LOST con 0 salas")
        void resultLost() throws Exception {
            String gameId = lostGame();

            api.result(gameId)
                    .andExpect(jsonPath("$.result").value("LOST"))
                    .andExpect(jsonPath("$.completedRoomsCount").value(0))
                    .andExpect(jsonPath("$.message").value("El laboratorio quedó bloqueado en la Constitution Room."));
        }

        @Test
        @DisplayName("SPEC-015.3: el resultado de una partida en curso devuelve 409 GAME_NOT_FINISHED")
        void resultInProgress() throws Exception {
            expectProblem(api.result(api.startGame()), 409, "GAME_NOT_FINISHED");
        }
    }

    @Nested
    @DisplayName("Historia 5: integridad")
    class Integrity {

        @Test
        @DisplayName("SPEC-011.1: consultar la sala 3 estando en la 1 devuelve 409 ROOM_LOCKED sin preguntas")
        void lockedRoom() throws Exception {
            String gameId = api.startGame();

            ResultActions rejected = api.room(gameId, 3);

            expectProblem(rejected, 409, "ROOM_LOCKED");
            assertThat(ApiClient.body(rejected)).doesNotContain("Q07", "statement", "options");
        }

        @Test
        @DisplayName("SPEC-011.2: en la sala 2, la sala 1 está COMPLETED y la 2 CURRENT")
        void completedAndCurrentRoom() throws Exception {
            String gameId = gameAt(4);

            api.room(gameId, 1).andExpect(status().isOk())
                    .andExpect(jsonPath("$.number").value(1))
                    .andExpect(jsonPath("$.name").value("Constitution Room"))
                    .andExpect(jsonPath("$.theme").value("Principios y restricciones"))
                    .andExpect(jsonPath("$.status").value("COMPLETED"));
            api.room(gameId, 2).andExpect(jsonPath("$.status").value("CURRENT"));
        }

        @ParameterizedTest(name = "sala {0}")
        @ValueSource(ints = {0, 6})
        @DisplayName("SPEC-011.3: una sala fuera de 1–5 devuelve 404 ROOM_NOT_FOUND")
        void roomOutOfRange(int roomNumber) throws Exception {
            expectProblem(api.room(api.startGame(), roomNumber), 404, "ROOM_NOT_FOUND");
        }

        @Test
        @DisplayName("SPEC-018.1: la consulta de una sala no contiene ninguna clave de respuesta")
        void roomResponseHasNoKey() throws Exception {
            String gameId = gameAt(4);

            String body = ApiClient.body(api.room(gameId, 1));

            assertThat(body).doesNotContain("correct", "options", "Q01", "Q02", "Q03");
        }

        @Test
        @DisplayName("SPEC-012.1: la opción \"E\" devuelve 400 INVALID_OPTION y conserva 3 intentos")
        void invalidOption() throws Exception {
            String gameId = api.startGame();

            expectProblem(api.answer(gameId, "Q01", "E"), 400, "INVALID_OPTION");
            api.game(gameId).andExpect(jsonPath("$.remainingAttempts").value(3));
        }

        @Test
        @DisplayName("SPEC-012.2: responder Q01 estando en Q02 devuelve 409 QUESTION_NOT_CURRENT y no cambia el progreso")
        void previousQuestion() throws Exception {
            String gameId = gameAt(2);
            String before = ApiClient.body(api.game(gameId));

            ResultActions rejected = api.answer(gameId, "Q01", "B");

            expectProblem(rejected, 409, "QUESTION_NOT_CURRENT");
            rejected.andExpect(jsonPath("$.currentQuestionId").value("Q02"));
            assertThat(ApiClient.body(api.game(gameId))).isEqualTo(before);
        }

        @Test
        @DisplayName("SPEC-012.3: responder Q07 (sala bloqueada) estando en Q01 se rechaza y los intentos no cambian")
        void lockedRoomQuestion() throws Exception {
            String gameId = api.startGame();

            expectProblem(api.answer(gameId, "Q07", "B"), 409, "QUESTION_NOT_CURRENT");
            api.game(gameId).andExpect(jsonPath("$.remainingAttempts").value(3));
        }

        @Test
        @DisplayName("SPEC-012.4: \" b \" en Q01 se procesa como B y es acierto")
        void normalizedOption() throws Exception {
            String gameId = api.startGame();

            api.answer(gameId, "Q01", " b ")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.selectedOption").value("B"))
                    .andExpect(jsonPath("$.correct").value(true));
        }

        @ParameterizedTest(name = "{0}")
        @ValueSource(strings = {
                "{\"option\":\"B\"}",
                "{\"questionId\":\"Q01\"}",
                "{\"questionId\":\"\",\"option\":\"B\"}",
                "{}",
                "no es json",
                ""})
        @DisplayName("SPEC-012: un cuerpo inválido o sin questionId/option devuelve 400 VALIDATION_ERROR sin consumir intentos")
        void invalidBody(String json) throws Exception {
            String gameId = api.startGame();

            expectProblem(api.answerRaw(gameId, json), 400, "VALIDATION_ERROR");
            api.game(gameId).andExpect(jsonPath("$.remainingAttempts").value(3));
        }

        @Test
        @DisplayName("SPEC-019.1: toda operación sobre una partida inexistente devuelve 404 GAME_NOT_FOUND")
        void unknownGame() throws Exception {
            String unknown = "00000000-0000-4000-8000-000000000000";

            expectProblem(api.game(unknown), 404, "GAME_NOT_FOUND");
            expectProblem(api.currentQuestion(unknown), 404, "GAME_NOT_FOUND");
            expectProblem(api.answer(unknown, "Q01", "B"), 404, "GAME_NOT_FOUND");
            expectProblem(api.room(unknown, 1), 404, "GAME_NOT_FOUND");
            expectProblem(api.result(unknown), 404, "GAME_NOT_FOUND");
        }

        @Test
        @DisplayName("SPEC-019.2: un identificador sin formato UUID devuelve 400 INVALID_GAME_ID en toda operación")
        void invalidGameId() throws Exception {
            String invalid = "no-es-un-uuid";

            expectProblem(api.game(invalid), 400, "INVALID_GAME_ID");
            expectProblem(api.currentQuestion(invalid), 400, "INVALID_GAME_ID");
            expectProblem(api.answer(invalid, "Q01", "B"), 400, "INVALID_GAME_ID");
            expectProblem(api.room(invalid, 1), 400, "INVALID_GAME_ID");
            expectProblem(api.result(invalid), 400, "INVALID_GAME_ID");
        }

        @Test
        @DisplayName("SPEC-011: un número de sala no entero devuelve 400 VALIDATION_ERROR")
        void nonNumericRoom() throws Exception {
            expectProblem(api.room(api.startGame(), "tres"), 400, "VALIDATION_ERROR");
        }

        @Test
        @DisplayName("Los errores incluyen instance con la ruta de la solicitud (RFC 9457)")
        void problemInstance() throws Exception {
            String gameId = api.startGame();

            api.room(gameId, 3).andExpect(jsonPath("$.instance").value(endsWith("/rooms/3")));
        }
    }

    @Test
    @DisplayName("CLR-015: las respuestas y los errores declaran charset UTF-8 y conservan los acentos")
    void responsesDeclareUtf8() throws Exception {
        String gameId = api.startGame();

        api.currentQuestion(gameId)
                .andExpect(header().string("Content-Type", containsString("charset=UTF-8")))
                .andExpect(jsonPath("$.statement").value(containsString("¿Cuál es el propósito")));
        api.room(gameId, 3)
                .andExpect(header().string("Content-Type", containsString("charset=UTF-8")))
                .andExpect(jsonPath("$.detail").value(containsString("está bloqueada")));
    }

    @Nested
    @DisplayName("Documentación OpenAPI (T049)")
    class OpenApiDocumentation {

        private static final String SAMPLE_GAME_ID = "3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90";

        @Test
        @DisplayName("RF-009: /v3/api-docs publica descripciones de los DTOs y ejemplos de cada código de error")
        void publishesSchemasAndErrorExamples() throws Exception {
            String errors = "$.paths['/api/v1/games/{gameId}%s'].%s.responses['%s'].content['application/problem+json'].examples.%s";
            api.fetch("/v3/api-docs").andExpect(status().isOk())
                    .andExpect(jsonPath("$.components.schemas.GameResponse.properties.remainingAttempts.description").isNotEmpty())
                    .andExpect(jsonPath("$.components.schemas.AnswerFeedbackResponse.properties.correctOption.description").isNotEmpty())
                    .andExpect(jsonPath("$.components.schemas.QuestionResponse.description").value(containsString("Nunca incluye")))
                    .andExpect(jsonPath("$.paths['/api/v1/games'].post.responses['201'].headers.Location").exists())
                    .andExpect(jsonPath(errors.formatted("", "get", "400", "INVALID_GAME_ID")).exists())
                    .andExpect(jsonPath(errors.formatted("", "get", "404", "GAME_NOT_FOUND")).exists())
                    .andExpect(jsonPath(errors.formatted("/current-question", "get", "409", "GAME_FINISHED")).exists())
                    .andExpect(jsonPath(errors.formatted("/answers", "post", "400", "VALIDATION_ERROR")).exists())
                    .andExpect(jsonPath(errors.formatted("/answers", "post", "400", "INVALID_OPTION")).exists())
                    .andExpect(jsonPath(errors.formatted("/answers", "post", "409", "QUESTION_NOT_CURRENT")).exists())
                    .andExpect(jsonPath(errors.formatted("/rooms/{roomNumber}", "get", "404", "ROOM_NOT_FOUND")).exists())
                    .andExpect(jsonPath(errors.formatted("/rooms/{roomNumber}", "get", "409", "ROOM_LOCKED")).exists())
                    .andExpect(jsonPath(errors.formatted("/result", "get", "409", "GAME_NOT_FINISHED")).exists());
        }

        @Test
        @DisplayName("RF-009: cada ejemplo de error documentado coincide con el error que devuelve la API")
        void errorExamplesMatchRealResponses() throws Exception {
            String inProgress = api.startGame();
            String lost = lostGame();

            assertMatches(GameController.EXAMPLE_INVALID_GAME_ID, api.game("abc"));
            assertMatches(GameController.EXAMPLE_GAME_NOT_FOUND, api.game(SAMPLE_GAME_ID));
            assertMatches(GameController.EXAMPLE_GAME_FINISHED, api.answer(lost, "Q01", "B"));
            assertMatches(GameController.EXAMPLE_VALIDATION_ERROR, api.answerRaw(inProgress, "{\"questionId\":\"Q01\"}"));
            assertMatches(GameController.EXAMPLE_INVALID_OPTION, api.answer(inProgress, "Q01", "E"));
            assertMatches(GameController.EXAMPLE_QUESTION_NOT_CURRENT, api.answer(inProgress, "Q07", "B"));
            assertMatches(GameController.EXAMPLE_ROOM_LOCKED, api.room(inProgress, 3));
            assertMatches(GameController.EXAMPLE_ROOM_NOT_FOUND, api.room(inProgress, 6));
            assertMatches(GameController.EXAMPLE_GAME_NOT_FINISHED, api.result(inProgress));
        }

        /**
         * Compara todos los campos del ejemplo con la respuesta real. Los valores que contienen el
         * identificador de ejemplo varían con cada partida, salvo en GAME_NOT_FOUND, donde la prueba
         * usa ese mismo identificador.
         */
        private void assertMatches(String example, ResultActions actual) {
            Map<String, Object> expected = JsonPath.read(example, "$");
            Map<String, Object> real = JsonPath.read(ApiClient.body(actual), "$");
            Object code = expected.get("code");
            assertThat(real.keySet()).as("campos de %s", code).isEqualTo(expected.keySet());
            expected.forEach((key, value) -> {
                boolean variesPerGame = String.valueOf(value).contains(SAMPLE_GAME_ID) && !"GAME_NOT_FOUND".equals(code);
                if (!variesPerGame) {
                    assertThat(real.get(key)).as("%s.%s", code, key).isEqualTo(value);
                }
            });
        }
    }

    @Test
    @DisplayName("Constitución, sección 4: la documentación OpenAPI y Swagger UI están disponibles")
    void openApiDocs() throws Exception {
        api.fetch("/v3/api-docs").andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Escape the Specs API"))
                .andExpect(jsonPath("$.paths['/api/v1/games/{gameId}/answers']").exists());
        api.fetch("/swagger-ui/index.html").andExpect(status().isOk());
    }
}
