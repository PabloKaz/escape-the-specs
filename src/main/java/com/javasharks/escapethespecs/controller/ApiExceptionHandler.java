package com.javasharks.escapethespecs.controller;

import com.javasharks.escapethespecs.exception.GameFinishedException;
import com.javasharks.escapethespecs.exception.GameNotFinishedException;
import com.javasharks.escapethespecs.exception.GameNotFoundException;
import com.javasharks.escapethespecs.exception.InvalidOptionException;
import com.javasharks.escapethespecs.exception.QuestionNotCurrentException;
import com.javasharks.escapethespecs.exception.RoomLockedException;
import com.javasharks.escapethespecs.exception.RoomNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Traduce las excepciones a respuestas Problem Details (RFC 9457) con la propiedad {@code code}
 * (plan.md §5.3). Ningún error modifica la partida: las validaciones ocurren antes de cambiar el
 * estado.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    /** Códigos de error de la API, con su estado HTTP y su título. */
    enum ApiError {
        INVALID_GAME_ID(HttpStatus.BAD_REQUEST, "Identificador de partida inválido"),
        VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Solicitud inválida"),
        INVALID_OPTION(HttpStatus.BAD_REQUEST, "Opción inválida"),
        GAME_NOT_FOUND(HttpStatus.NOT_FOUND, "Partida inexistente"),
        ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "Sala inexistente"),
        GAME_FINISHED(HttpStatus.CONFLICT, "Partida terminada"),
        QUESTION_NOT_CURRENT(HttpStatus.CONFLICT, "Pregunta no vigente"),
        ROOM_LOCKED(HttpStatus.CONFLICT, "Sala bloqueada"),
        GAME_NOT_FINISHED(HttpStatus.CONFLICT, "Partida en curso");

        private final HttpStatus status;
        private final String title;

        ApiError(HttpStatus status, String title) {
            this.status = status;
            this.title = title;
        }

        ProblemDetail problem(String detail, String path) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
            problem.setType(URI.create("urn:escape-the-specs:problem:"
                    + name().toLowerCase(Locale.ROOT).replace('_', '-')));
            problem.setTitle(title);
            problem.setInstance(URI.create(path));
            problem.setProperty("code", name());
            return problem;
        }
    }

    @ExceptionHandler(GameNotFoundException.class)
    ProblemDetail handleGameNotFound(GameNotFoundException ex, HttpServletRequest request) {
        return ApiError.GAME_NOT_FOUND.problem(ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(GameFinishedException.class)
    ProblemDetail handleGameFinished(GameFinishedException ex, HttpServletRequest request) {
        ProblemDetail problem = ApiError.GAME_FINISHED.problem(ex.getMessage(), request.getRequestURI());
        problem.setProperty("gameStatus", ex.getStatus().name());
        return problem;
    }

    @ExceptionHandler(QuestionNotCurrentException.class)
    ProblemDetail handleQuestionNotCurrent(QuestionNotCurrentException ex, HttpServletRequest request) {
        ProblemDetail problem = ApiError.QUESTION_NOT_CURRENT.problem(ex.getMessage(), request.getRequestURI());
        problem.setProperty("currentQuestionId", ex.getCurrentQuestionId());
        return problem;
    }

    @ExceptionHandler(InvalidOptionException.class)
    ProblemDetail handleInvalidOption(InvalidOptionException ex, HttpServletRequest request) {
        return ApiError.INVALID_OPTION.problem(ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(RoomLockedException.class)
    ProblemDetail handleRoomLocked(RoomLockedException ex, HttpServletRequest request) {
        return ApiError.ROOM_LOCKED.problem(ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(RoomNotFoundException.class)
    ProblemDetail handleRoomNotFound(RoomNotFoundException ex, HttpServletRequest request) {
        return ApiError.ROOM_NOT_FOUND.problem(ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(GameNotFinishedException.class)
    ProblemDetail handleGameNotFinished(GameNotFinishedException ex, HttpServletRequest request) {
        return ApiError.GAME_NOT_FINISHED.problem(ex.getMessage(), request.getRequestURI());
    }

    /** Falta {@code questionId} u {@code option}, o están vacíos (SPEC-012). */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(" "));
        return respond(ApiError.VALIDATION_ERROR.problem(detail, path(request)), headers, request, ex);
    }

    /** El cuerpo falta o no es JSON válido (SPEC-012). */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ApiError.VALIDATION_ERROR.problem(
                "El cuerpo de la solicitud falta o no es JSON válido. Formato esperado: "
                        + "{\"questionId\": \"Q01\", \"option\": \"A\"}.",
                path(request));
        return respond(problem, headers, request, ex);
    }

    /** Identificador de partida que no es UUID (CLR-010) o número de sala que no es entero. */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem;
        if (ex instanceof MethodArgumentTypeMismatchException mismatch && "gameId".equals(mismatch.getName())) {
            problem = ApiError.INVALID_GAME_ID.problem("El identificador de partida '" + mismatch.getValue()
                    + "' no tiene un formato válido (se espera un UUID).", path(request));
        } else {
            String name = ex instanceof MethodArgumentTypeMismatchException mismatch
                    ? mismatch.getName() : ex.getPropertyName();
            problem = ApiError.VALIDATION_ERROR.problem(
                    "El valor '" + ex.getValue() + "' no es válido para '" + name + "'.", path(request));
        }
        return respond(problem, headers, request, ex);
    }

    private static String path(WebRequest request) {
        return request instanceof ServletWebRequest servlet ? servlet.getRequest().getRequestURI() : "/";
    }

    private ResponseEntity<Object> respond(ProblemDetail problem, HttpHeaders headers, WebRequest request, Exception ex) {
        return handleExceptionInternal(ex, problem, headers, HttpStatusCode.valueOf(problem.getStatus()), request);
    }
}
