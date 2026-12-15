package com.javasharks.escapethespecs.controller;

import com.javasharks.escapethespecs.dto.AnswerFeedbackResponse;
import com.javasharks.escapethespecs.dto.AnswerRequest;
import com.javasharks.escapethespecs.dto.FinalResultResponse;
import com.javasharks.escapethespecs.dto.GameResponse;
import com.javasharks.escapethespecs.dto.QuestionResponse;
import com.javasharks.escapethespecs.dto.RoomResponse;
import com.javasharks.escapethespecs.dto.StartGameResponse;
import com.javasharks.escapethespecs.mapper.GameMapper;
import com.javasharks.escapethespecs.model.AnswerOutcome;
import com.javasharks.escapethespecs.model.GameSnapshot;
import com.javasharks.escapethespecs.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * API REST del juego (contracts/rest-api.md). Solo traduce HTTP ↔ servicio; las reglas viven en el
 * modelo (constitución, principio III).
 *
 * <p>Las anotaciones de OpenAPI documentan cada respuesta de error con un ejemplo Problem Details
 * real (T049), para que Swagger UI muestre exactamente lo que devuelve la API.
 */
@Tag(name = "Partidas", description = "Iniciar, jugar y consultar partidas de Escape the Specs")
@RestController
@RequestMapping(path = "/api/v1/games", produces = "application/json")
public class GameController {

    private static final String PROBLEM_JSON = "application/problem+json";
    private static final String GAME = "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90";

    // ----- Ejemplos de errores (plan.md §5.3; mismos textos que ApiExceptionHandler) -----

    static final String EXAMPLE_INVALID_GAME_ID = """
            {"type": "urn:escape-the-specs:problem:invalid-game-id", "title": "Identificador de partida inválido",
             "status": 400, "detail": "El identificador de partida 'abc' no tiene un formato válido (se espera un UUID).",
             "instance": "/api/v1/games/abc", "code": "INVALID_GAME_ID"}""";

    static final String EXAMPLE_GAME_NOT_FOUND = """
            {"type": "urn:escape-the-specs:problem:game-not-found", "title": "Partida inexistente", "status": 404,
             "detail": "No existe una partida con el identificador 3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90.",
             "instance": "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90", "code": "GAME_NOT_FOUND"}""";

    static final String EXAMPLE_GAME_FINISHED = """
            {"type": "urn:escape-the-specs:problem:game-finished", "title": "Partida terminada", "status": 409,
             "detail": "La partida ya terminó: el laboratorio quedó bloqueado. Iniciá una partida nueva para volver a jugar.",
             "instance": "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90/answers", "code": "GAME_FINISHED", "gameStatus": "LOST"}""";

    static final String EXAMPLE_VALIDATION_ERROR = """
            {"type": "urn:escape-the-specs:problem:validation-error", "title": "Solicitud inválida", "status": 400,
             "detail": "La opción es obligatoria.", "instance": "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90/answers", "code": "VALIDATION_ERROR"}""";

    static final String EXAMPLE_INVALID_OPTION = """
            {"type": "urn:escape-the-specs:problem:invalid-option", "title": "Opción inválida", "status": 400,
             "detail": "La opción 'E' no es válida. Elegí una de las opciones A, B, C o D.",
             "instance": "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90/answers", "code": "INVALID_OPTION"}""";

    static final String EXAMPLE_QUESTION_NOT_CURRENT = """
            {"type": "urn:escape-the-specs:problem:question-not-current", "title": "Pregunta no vigente", "status": 409,
             "detail": "La pregunta Q07 no es la pregunta actual. La pregunta actual es Q01.",
             "instance": "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90/answers", "code": "QUESTION_NOT_CURRENT", "currentQuestionId": "Q01"}""";

    static final String EXAMPLE_ROOM_LOCKED = """
            {"type": "urn:escape-the-specs:problem:room-locked", "title": "Sala bloqueada", "status": 409,
             "detail": "La sala 3 (Clarification Room) está bloqueada. Completá la sala actual para desbloquearla.",
             "instance": "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90/rooms/3", "code": "ROOM_LOCKED"}""";

    static final String EXAMPLE_ROOM_NOT_FOUND = """
            {"type": "urn:escape-the-specs:problem:room-not-found", "title": "Sala inexistente", "status": 404,
             "detail": "La sala 6 no existe. Las salas van de la 1 a la 5.",
             "instance": "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90/rooms/6", "code": "ROOM_NOT_FOUND"}""";

    static final String EXAMPLE_GAME_NOT_FINISHED = """
            {"type": "urn:escape-the-specs:problem:game-not-finished", "title": "Partida en curso", "status": 409,
             "detail": "La partida 3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90 todavía está en curso: el resultado final estará disponible cuando termine. Consultá el progreso para ver su estado actual.",
             "instance": "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90/result", "code": "GAME_NOT_FINISHED"}""";

    private final GameService gameService;
    private final GameMapper gameMapper;

    public GameController(GameService gameService, GameMapper gameMapper) {
        this.gameService = gameService;
        this.gameMapper = gameMapper;
    }

    @Operation(summary = "Iniciar una partida",
            description = "Crea una partida nueva en la Constitution Room, primera pregunta y 3 intentos. "
                    + "También se usa para volver a jugar. SPEC-001, SPEC-016.")
    @ApiResponse(responseCode = "201", description = "Partida creada, con su primera pregunta",
            headers = @Header(name = "Location", description = "URL de la partida creada",
                    schema = @Schema(type = "string", example = GAME)))
    @PostMapping
    public ResponseEntity<StartGameResponse> startGame() {
        GameSnapshot snapshot = gameService.startGame();
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{gameId}").buildAndExpand(snapshot.id()).toUri();
        return ResponseEntity.created(location).body(gameMapper.toStartGameResponse(snapshot));
    }

    @Operation(summary = "Consultar estado y progreso", description = "SPEC-014, SPEC-019.")
    @ApiResponse(responseCode = "200", description = "Estado de la partida")
    @ApiResponse(responseCode = "400", description = "Identificador sin formato UUID",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "INVALID_GAME_ID", value = EXAMPLE_INVALID_GAME_ID)))
    @ApiResponse(responseCode = "404", description = "La partida no existe",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "GAME_NOT_FOUND", value = EXAMPLE_GAME_NOT_FOUND)))
    @GetMapping("/{gameId}")
    public GameResponse getGame(@Parameter(description = "Identificador de la partida (UUID)") @PathVariable UUID gameId) {
        return gameMapper.toGameResponse(gameService.getGame(gameId));
    }

    @Operation(summary = "Consultar la pregunta actual",
            description = "Enunciado y opciones A–D, nunca la respuesta correcta. SPEC-003, SPEC-018.")
    @ApiResponse(responseCode = "200", description = "Pregunta actual")
    @ApiResponse(responseCode = "400", description = "Identificador sin formato UUID",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "INVALID_GAME_ID", value = EXAMPLE_INVALID_GAME_ID)))
    @ApiResponse(responseCode = "404", description = "La partida no existe",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "GAME_NOT_FOUND", value = EXAMPLE_GAME_NOT_FOUND)))
    @ApiResponse(responseCode = "409", description = "La partida terminó: no hay pregunta actual",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "GAME_FINISHED", value = EXAMPLE_GAME_FINISHED)))
    @GetMapping("/{gameId}/current-question")
    public QuestionResponse getCurrentQuestion(
            @Parameter(description = "Identificador de la partida (UUID)") @PathVariable UUID gameId) {
        return gameMapper.toQuestionResponse(gameService.getCurrentQuestion(gameId));
    }

    @Operation(summary = "Responder la pregunta actual",
            description = "Valida la respuesta, actualiza la partida y devuelve la retroalimentación con la "
                    + "opción correcta de la pregunta respondida. Ningún error consume intentos. "
                    + "SPEC-004 a SPEC-010, SPEC-012, SPEC-013.")
    @ApiResponse(responseCode = "200", description = "Respuesta procesada")
    @ApiResponse(responseCode = "400", description = "Cuerpo inválido, opción inválida o identificador sin formato UUID",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = {
                            @ExampleObject(name = "VALIDATION_ERROR", value = EXAMPLE_VALIDATION_ERROR),
                            @ExampleObject(name = "INVALID_OPTION", value = EXAMPLE_INVALID_OPTION),
                            @ExampleObject(name = "INVALID_GAME_ID", value = EXAMPLE_INVALID_GAME_ID)}))
    @ApiResponse(responseCode = "404", description = "La partida no existe",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "GAME_NOT_FOUND", value = EXAMPLE_GAME_NOT_FOUND)))
    @ApiResponse(responseCode = "409", description = "La partida terminó o la pregunta no es la actual",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = {
                            @ExampleObject(name = "GAME_FINISHED", value = EXAMPLE_GAME_FINISHED),
                            @ExampleObject(name = "QUESTION_NOT_CURRENT", value = EXAMPLE_QUESTION_NOT_CURRENT)}))
    @PostMapping(path = "/{gameId}/answers", consumes = "application/json")
    public AnswerFeedbackResponse submitAnswer(
            @Parameter(description = "Identificador de la partida (UUID)") @PathVariable UUID gameId,
            @Valid @RequestBody AnswerRequest request) {
        AnswerOutcome outcome = gameService.submitAnswer(gameId, request.questionId(), request.option());
        return gameMapper.toFeedback(gameId, outcome);
    }

    @Operation(summary = "Consultar una sala",
            description = "Devuelve una sala completada o la actual; las bloqueadas no son accesibles. SPEC-011.")
    @ApiResponse(responseCode = "200", description = "Sala accesible")
    @ApiResponse(responseCode = "400", description = "Identificador sin formato UUID o número de sala no entero",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "INVALID_GAME_ID", value = EXAMPLE_INVALID_GAME_ID)))
    @ApiResponse(responseCode = "404", description = "La sala o la partida no existen",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = {
                            @ExampleObject(name = "ROOM_NOT_FOUND", value = EXAMPLE_ROOM_NOT_FOUND),
                            @ExampleObject(name = "GAME_NOT_FOUND", value = EXAMPLE_GAME_NOT_FOUND)}))
    @ApiResponse(responseCode = "409", description = "La sala está bloqueada",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "ROOM_LOCKED", value = EXAMPLE_ROOM_LOCKED)))
    @GetMapping("/{gameId}/rooms/{roomNumber}")
    public RoomResponse getRoom(
            @Parameter(description = "Identificador de la partida (UUID)") @PathVariable UUID gameId,
            @Parameter(description = "Número de sala, de 1 a 5", example = "1") @PathVariable int roomNumber) {
        return gameMapper.toRoomResponse(gameService.getRoom(gameId, roomNumber));
    }

    @Operation(summary = "Consultar el resultado final", description = "SPEC-015.")
    @ApiResponse(responseCode = "200", description = "Resultado de la partida terminada")
    @ApiResponse(responseCode = "400", description = "Identificador sin formato UUID",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "INVALID_GAME_ID", value = EXAMPLE_INVALID_GAME_ID)))
    @ApiResponse(responseCode = "404", description = "La partida no existe",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "GAME_NOT_FOUND", value = EXAMPLE_GAME_NOT_FOUND)))
    @ApiResponse(responseCode = "409", description = "La partida sigue en curso",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "GAME_NOT_FINISHED", value = EXAMPLE_GAME_NOT_FINISHED)))
    @GetMapping("/{gameId}/result")
    public FinalResultResponse getFinalResult(
            @Parameter(description = "Identificador de la partida (UUID)") @PathVariable UUID gameId) {
        return gameMapper.toFinalResult(gameService.getFinalResult(gameId));
    }
}
