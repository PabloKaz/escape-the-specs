# Contrato de la API REST: Escape the Specs v1

Base: `http://localhost:8080/api/v1` · Formato: JSON (`charset=UTF-8`) · Errores: Problem Details (RFC 9457)
· Especificación OpenAPI generada: `/v3/api-docs` · Swagger UI: `/swagger-ui.html`

## 1. Iniciar partida — `POST /games`

SPEC-001, SPEC-016. Sin cuerpo. Respuesta `201 Created` con cabecera
`Location: /api/v1/games/{gameId}`.

```json
{
  "game": {
    "gameId": "3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90",
    "status": "IN_PROGRESS",
    "currentRoom": { "number": 1, "name": "Constitution Room", "theme": "Principios y restricciones" },
    "currentQuestionId": "Q01",
    "currentQuestionNumber": 1,
    "positionInRoom": 1,
    "remainingAttempts": 3,
    "completedQuestionIds": [],
    "completedQuestionsCount": 0,
    "completedRoomsCount": 0,
    "lastAnswer": null,
    "message": "Despertaste en el laboratorio. Estás en la Constitution Room."
  },
  "currentQuestion": {
    "id": "Q01",
    "number": 1,
    "roomNumber": 1,
    "roomName": "Constitution Room",
    "positionInRoom": 1,
    "statement": "¿Cuál es el propósito principal de una Constitution en SDD?",
    "options": [
      { "letter": "A", "text": "Definir las tareas que deben implementar los desarrolladores." },
      { "letter": "B", "text": "Establecer los principios, estándares y restricciones que guiarán el desarrollo." },
      { "letter": "C", "text": "Documentar los endpoints de la aplicación." },
      { "letter": "D", "text": "Registrar los resultados de las pruebas." }
    ]
  }
}
```

## 2. Estado y progreso — `GET /games/{gameId}`

SPEC-014, CLR-005, CLR-006. Respuesta `200` con un `GameResponse` (mismo formato que `game` en el
punto 1). Tras una respuesta, `lastAnswer` contiene:

```json
{ "questionId": "Q01", "selectedOption": "A", "correct": false,
  "correctOption": { "letter": "B", "text": "Establecer los principios, estándares y restricciones que guiarán el desarrollo." } }
```

En una partida terminada, `currentQuestionId`, `currentQuestionNumber` y `positionInRoom` son
`null`, y `currentRoom` es la sala donde terminó.

## 3. Pregunta actual — `GET /games/{gameId}/current-question`

SPEC-003, SPEC-018. Respuesta `200` con un `QuestionResponse` (formato de `currentQuestion` en el
punto 1). Nunca incluye la opción correcta. Partida terminada → `409 GAME_FINISHED`.

## 4. Responder — `POST /games/{gameId}/answers`

SPEC-004 a SPEC-010, SPEC-012, SPEC-013.

Solicitud:

```json
{ "questionId": "Q01", "option": "A" }
```

Respuesta `200`:

```json
{
  "gameId": "3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90",
  "questionId": "Q01",
  "selectedOption": "A",
  "correct": false,
  "correctOption": { "letter": "B", "text": "Establecer los principios, estándares y restricciones que guiarán el desarrollo." },
  "remainingAttempts": 2,
  "status": "IN_PROGRESS",
  "currentRoomNumber": 1,
  "currentQuestionId": "Q01",
  "completedRoomsCount": 0,
  "roomCompleted": false,
  "message": "Respuesta incorrecta. La opción correcta era B. Te quedan 2 intentos en esta sala."
}
```

Mensajes según el caso: acierto ("¡Correcto! ..."), sala completada ("... La puerta se abre: entrás
a la Specification Room. Tus intentos vuelven a 3."), victoria ("¡Correcto! ¡Escapaste del laboratorio!
Completaste las 5 salas.") y derrota ("Te quedaste sin intentos. El laboratorio
quedó bloqueado.").

Errores: `400 VALIDATION_ERROR` (falta un campo), `400 INVALID_OPTION`, `404 GAME_NOT_FOUND`,
`409 QUESTION_NOT_CURRENT` (incluye `currentQuestionId`), `409 GAME_FINISHED` (incluye
`gameStatus`). Ninguno modifica la partida.

## 5. Sala — `GET /games/{gameId}/rooms/{roomNumber}`

SPEC-011, CLR-003. Respuesta `200`:

```json
{ "number": 1, "name": "Constitution Room", "theme": "Principios y restricciones",
  "status": "COMPLETED" }
```

`status`: `COMPLETED` o `CURRENT`. Sala bloqueada → `409 ROOM_LOCKED`; número fuera de 1–5 →
`404 ROOM_NOT_FOUND`.

## 6. Resultado final — `GET /games/{gameId}/result`

SPEC-015, CLR-007. Respuesta `200`:

```json
{ "gameId": "3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90", "result": "LOST",
  "completedRoomsCount": 2, "message": "El laboratorio quedó bloqueado en la Clarification Room." }
```

Partida en curso → `409 GAME_NOT_FINISHED`.

## 7. Formato de error

```json
{
  "type": "urn:escape-the-specs:problem:room-locked",
  "title": "Sala bloqueada",
  "status": 409,
  "detail": "La sala 3 (Clarification Room) está bloqueada. Completá la sala actual para desbloquearla.",
  "instance": "/api/v1/games/3f0c7a52-2b7e-4d61-9a0e-1c4f2d5b8e90/rooms/3",
  "code": "ROOM_LOCKED"
}
```

| `code` | HTTP |
|---|---|
| `INVALID_GAME_ID`, `VALIDATION_ERROR`, `INVALID_OPTION` | 400 |
| `GAME_NOT_FOUND`, `ROOM_NOT_FOUND` | 404 |
| `GAME_FINISHED`, `QUESTION_NOT_CURRENT`, `ROOM_LOCKED`, `GAME_NOT_FINISHED` | 409 |

Todas las respuestas (éxito y error) declaran `charset=UTF-8` en `Content-Type`. Un número de sala
que no es entero (`/rooms/tres`) devuelve `400 VALIDATION_ERROR`.
