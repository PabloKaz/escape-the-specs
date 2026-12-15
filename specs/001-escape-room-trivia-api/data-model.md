# Modelo de datos: Escape the Specs

**Fecha**: 2026-12-15 | **Plan**: `plan.md` | **Paquete**: `com.javasharks.escapethespecs.model`

## Entidades

### Game (agregado)

| Atributo | Tipo | Regla |
|---|---|---|
| `id` | UUID | Generado al iniciar; inmutable; único (SPEC-001.3) |
| `rooms` | `List<Room>` | Referencia al banco inmutable (5 salas) |
| `status` | `GameStatus` | Inicia en `IN_PROGRESS`; termina en `WON` o `LOST` |
| `currentRoomIndex` | int (0–4) | Sala actual; avanza solo al completar la sala |
| `currentQuestionIndex` | int (0–2) | Posición de la pregunta actual dentro de la sala |
| `remainingAttempts` | int (0–3) | 3 al iniciar y al entrar a cada sala; −1 por error |
| `completedQuestionIds` | `List<String>` ordenada | Preguntas respondidas correctamente |
| `completedRoomsCount` | int (0–5) | Salas con sus 3 preguntas correctas |
| `lastAnswer` | `AnswerOutcome` o `null` | Resultado de la última respuesta procesada |

**Invariantes**

- `status == WON` ⇔ `completedQuestionIds.size() == 15` ⇔ `completedRoomsCount == 5`.
- `status == LOST` ⇒ `remainingAttempts == 0`.
- `status == IN_PROGRESS` ⇒ `1 ≤ remainingAttempts ≤ 3`.
- `completedRoomsCount == currentRoomIndex` salvo en `WON` (donde vale 5).
- Las salas con índice `> currentRoomIndex` están bloqueadas; las de índice `< currentRoomIndex`,
  completadas.

**Operaciones**

| Operación | Precondición | Efecto |
|---|---|---|
| `start(rooms)` | Banco válido | Nueva partida en sala 1, pregunta 1, 3 intentos |
| `currentQuestion()` | `IN_PROGRESS`, si no `GameFinishedException` | Devuelve la pregunta actual |
| `answer(questionId, letter)` | `IN_PROGRESS` y `questionId` igual a la actual; si no, excepción | Aplica las transiciones de la tabla siguiente y devuelve `AnswerOutcome` |
| `roomStatus(number)` | 1 ≤ number ≤ 5 | `COMPLETED`, `CURRENT` o `LOCKED` |

### Transiciones de `answer`

| Situación | Nuevo estado |
|---|---|
| Correcta, no es la última de la sala | Pregunta completada; `currentQuestionIndex + 1`; intentos sin cambio |
| Correcta, última de una sala 1–4 | Pregunta y sala completadas; `currentRoomIndex + 1`; `currentQuestionIndex = 0`; intentos = 3 |
| Correcta, pregunta 15 | Pregunta y sala completadas (5); `status = WON` |
| Incorrecta, intentos > 1 | Intentos − 1; misma pregunta |
| Incorrecta, intentos = 1 | Intentos = 0; `status = LOST`; la sala actual no cuenta como completada |

### Room

| Atributo | Tipo | Regla |
|---|---|---|
| `number` | int | 1–5, consecutivo |
| `name` | String | Constitution, Specification, Clarification, Planning o Validation Room |
| `theme` | String | Temática de la sección 3.1 del enunciado |
| `questions` | `List<Question>` | Exactamente 3, en orden |

### Question

| Atributo | Tipo | Regla |
|---|---|---|
| `id` | String | `Q01`–`Q15`, único |
| `number` | int | 1–15, orden global |
| `roomNumber` | int | Sala a la que pertenece |
| `positionInRoom` | int | 1–3 |
| `statement` | String | Texto literal del enunciado |
| `options` | `List<Option>` | Exactamente 4, letras A–D en orden |
| `correctLetter` | `OptionLetter` | Dato reservado; nunca se mapea a un DTO de consulta |

### Option

| Atributo | Tipo |
|---|---|
| `letter` | `OptionLetter` |
| `text` | String |

### AnswerOutcome

| Atributo | Tipo |
|---|---|
| `questionId` | String |
| `selectedLetter` | `OptionLetter` |
| `correct` | boolean |
| `correctOption` | `Option` (revelada) |
| `remainingAttempts` | int |
| `statusAfter` | `GameStatus` |
| `roomCompleted` | boolean |
| `currentRoom` | `Room` (sala actual después de responder) |
| `currentQuestionId` | String o `null` si la partida terminó |
| `completedRoomsCount` | int |

Los tres últimos campos se agregaron en la implementación para que la retroalimentación refleje el
estado posterior a la respuesta en una sola lectura atómica (SPEC-013.1, SPEC-013.2; `analysis.md`
§8, D1).

### GameSnapshot

Vista inmutable del estado de una partida tomada dentro de la sección sincronizada (CLR-013): `id`,
`status`, `currentRoom`, `currentQuestion` (`null` si terminó), `remainingAttempts`,
`completedQuestionIds`, `completedRoomsCount` y `lastAnswer`. Garantiza que cada consulta de
progreso sea consistente aunque haya respuestas concurrentes (SPEC-014, SPEC-017).

### RoomAccess

Sala accesible junto con su `RoomStatus` (`COMPLETED` o `CURRENT`); la produce `Game.accessRoom`,
que rechaza las salas bloqueadas (SPEC-011).

### Enumeraciones

- `GameStatus`: `IN_PROGRESS`, `WON`, `LOST`.
- `RoomStatus`: `COMPLETED`, `CURRENT`, `LOCKED`.
- `OptionLetter`: `A`, `B`, `C`, `D`; `parse(String)` normaliza espacios y mayúsculas (CLR-011) y
  rechaza el resto (CLR-001).

## Formato de `question-bank.json`

```json
{
  "rooms": [
    {
      "number": 1,
      "name": "Constitution Room",
      "theme": "Principios y restricciones",
      "questions": [
        {
          "id": "Q01",
          "statement": "¿Cuál es el propósito principal de una Constitution en SDD?",
          "options": { "A": "...", "B": "...", "C": "...", "D": "..." },
          "correct": "B"
        }
      ]
    }
  ]
}
```
