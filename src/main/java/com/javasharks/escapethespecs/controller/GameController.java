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
import io.swagger.v3.oas.annotations.media.Content;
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
 */
@Tag(name = "Partidas", description = "Iniciar, jugar y consultar partidas de Escape the Specs")
@RestController
@RequestMapping(path = "/api/v1/games", produces = "application/json")
public class GameController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final GameService gameService;
    private final GameMapper gameMapper;

    public GameController(GameService gameService, GameMapper gameMapper) {
        this.gameService = gameService;
        this.gameMapper = gameMapper;
    }

    @Operation(summary = "Iniciar una partida",
            description = "Crea una partida nueva en la Constitution Room, primera pregunta y 3 intentos. "
                    + "También se usa para volver a jugar. SPEC-001, SPEC-016.")
    @ApiResponse(responseCode = "201", description = "Partida creada")
    @PostMapping
    public ResponseEntity<StartGameResponse> startGame() {
        GameSnapshot snapshot = gameService.startGame();
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{gameId}").buildAndExpand(snapshot.id()).toUri();
        return ResponseEntity.created(location).body(gameMapper.toStartGameResponse(snapshot));
    }

    @Operation(summary = "Consultar estado y progreso", description = "SPEC-014, SPEC-019.")
    @ApiResponse(responseCode = "200", description = "Estado de la partida")
    @ApiResponse(responseCode = "400", description = "INVALID_GAME_ID",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "GAME_NOT_FOUND",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{gameId}")
    public GameResponse getGame(@Parameter(description = "Identificador de la partida (UUID)") @PathVariable UUID gameId) {
        return gameMapper.toGameResponse(gameService.getGame(gameId));
    }

    @Operation(summary = "Consultar la pregunta actual",
            description = "Enunciado y opciones A–D, nunca la respuesta correcta. SPEC-003, SPEC-018.")
    @ApiResponse(responseCode = "200", description = "Pregunta actual")
    @ApiResponse(responseCode = "409", description = "GAME_FINISHED",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{gameId}/current-question")
    public QuestionResponse getCurrentQuestion(@PathVariable UUID gameId) {
        return gameMapper.toQuestionResponse(gameService.getCurrentQuestion(gameId));
    }

    @Operation(summary = "Responder la pregunta actual",
            description = "Valida la respuesta, actualiza la partida y devuelve la retroalimentación. "
                    + "SPEC-004 a SPEC-010, SPEC-012, SPEC-013.")
    @ApiResponse(responseCode = "200", description = "Respuesta procesada")
    @ApiResponse(responseCode = "400", description = "VALIDATION_ERROR, INVALID_OPTION o INVALID_GAME_ID",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "GAME_FINISHED o QUESTION_NOT_CURRENT",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping(path = "/{gameId}/answers", consumes = "application/json")
    public AnswerFeedbackResponse submitAnswer(@PathVariable UUID gameId, @Valid @RequestBody AnswerRequest request) {
        AnswerOutcome outcome = gameService.submitAnswer(gameId, request.questionId(), request.option());
        return gameMapper.toFeedback(gameId, outcome);
    }

    @Operation(summary = "Consultar una sala",
            description = "Devuelve una sala completada o la actual; las bloqueadas no son accesibles. SPEC-011.")
    @ApiResponse(responseCode = "200", description = "Sala accesible")
    @ApiResponse(responseCode = "404", description = "ROOM_NOT_FOUND o GAME_NOT_FOUND",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "ROOM_LOCKED",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{gameId}/rooms/{roomNumber}")
    public RoomResponse getRoom(@PathVariable UUID gameId,
                                @Parameter(description = "Número de sala, de 1 a 5") @PathVariable int roomNumber) {
        return gameMapper.toRoomResponse(gameService.getRoom(gameId, roomNumber));
    }

    @Operation(summary = "Consultar el resultado final", description = "SPEC-015.")
    @ApiResponse(responseCode = "200", description = "Resultado de la partida terminada")
    @ApiResponse(responseCode = "409", description = "GAME_NOT_FINISHED",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{gameId}/result")
    public FinalResultResponse getFinalResult(@PathVariable UUID gameId) {
        return gameMapper.toFinalResult(gameService.getFinalResult(gameId));
    }
}
