# Plan de implementación: Escape the Specs — API REST de trivia en formato sala de escape

**Rama**: `001-escape-room-trivia-api` | **Fecha**: 2026-12-15 | **Spec**: `docs/spec.md` (v1.2)
| **Clarificaciones**: `docs/clarifications.md` | **Constitución**: `docs/constitution.md` v1.1.1

Documentos de diseño complementarios (Spec Kit, carpeta `specs/001-escape-room-trivia-api/`):
`research.md` (decisiones técnicas), `data-model.md` (modelo de dominio y transiciones),
`contracts/rest-api.md` (contrato detallado de la API) y `quickstart.md` (guía de verificación).

## 1. Resumen

Se construye una API REST en Java 17 con Spring Boot 4.2.0 que implementa el juego descrito en la
especificación: 5 salas, 15 preguntas, intentos por sala, desbloqueo secuencial, victoria y derrota.
La solución se organiza en capas MVC (Controller → Service → Model) con DTOs, mappers y un
repositorio en memoria. Las reglas del juego viven en el agregado de dominio `Game`; el servicio
coordina; el controlador solo traduce HTTP. La clave de respuestas nunca sale del backend antes de
procesar una respuesta, garantizado por tipos de salida que no tienen campo para ella.

## 2. Contexto técnico

| Aspecto | Decisión |
|---|---|
| Lenguaje / versión | Java 17 (LTS) |
| Dependencias principales | Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-validation`), springdoc-openapi 3.3.0 |
| Almacenamiento | En memoria (`ConcurrentHashMap<UUID, Game>`); banco de preguntas en `src/main/resources/question-bank.json` |
| Pruebas | JUnit Jupiter 6.1.3, AssertJ, Spring Boot Test + MockMvc, JaCoCo 0.8.16 (umbral 80 % de líneas en `model` y `service`) |
| Plataforma | JVM local (Windows, Linux o macOS); servidor embebido Tomcat en el puerto 8080 |
| Tipo de proyecto | Servicio web (API REST) de un solo módulo Maven |
| Objetivos de rendimiento | Cada operación responde en < 1 s en ejecución local (SC-005); 50 partidas simultáneas sin interferencia (SC-004) |
| Restricciones | Sin base de datos, sin autenticación, sin persistencia tras reinicio (RT-004, constitución VII) |
| Escala | Uso local o de evaluación: decenas de partidas concurrentes |

No quedan aspectos marcados como "NEEDS CLARIFICATION": las dudas técnicas se resolvieron en
`research.md` y las funcionales en `clarifications.md`.

## 3. Verificación de la constitución

*Gate previo al diseño y re-verificado después del diseño (sección 10).*

| Principio | Cómo lo cumple el diseño | Estado |
|---|---|---|
| I. Especificación primero | Cada componente y endpoint se justifica por SPEC (tabla de la sección 7); no hay endpoints sin SPEC. | Cumple |
| II. Backend autoritativo y protección de respuestas | Reglas en `Game`; `QuestionResponse` no tiene campo de clave; la respuesta solo transporta `questionId` y `option`; la clave no se registra en logs. | Cumple |
| III. MVC por capas | Paquetes `controller`, `service`, `model`, `dto`, `mapper`, `repository`, `exception`; dependencias en un solo sentido; prueba de arquitectura automatizada. | Cumple |
| IV. Pruebas obligatorias | Unitarias de `model` y `service`, integración MockMvc por endpoint, `@DisplayName` con SPEC, `jacoco:check` al 80 %. | Cumple |
| V. Trazabilidad | IDs SPEC/CLR/T en tareas, pruebas y commits; matriz en `validation.md`. | Cumple |
| VI. Clarificar antes de implementar | 18 clarificaciones registradas antes de este plan; ninguna abierta. | Cumple |
| VII. Simplicidad | Un solo módulo, estado en memoria, sin dependencias fuera del stack de la constitución. | Cumple |
| VIII. IA responsable | Plan generado con Spec Kit y revisado contra spec y constitución; `analysis.md` antes de implementar. | Cumple |

Sin violaciones: la sección *Seguimiento de complejidad* queda vacía.

## 4. Arquitectura MVC

### 4.1 Vista de capas

```text
            Cliente (Postman, Swagger UI, curl)
                          │  HTTP / JSON
┌─────────────────────────▼─────────────────────────┐
│ CONTROLLER   GameController                       │  endpoints, validación de formato,
│              ApiExceptionHandler                  │  códigos HTTP, Problem Details
│              (usa dto + mapper)                   │
└─────────────────────────┬─────────────────────────┘
                          │  invoca casos de uso con tipos del dominio
┌─────────────────────────▼─────────────────────────┐
│ SERVICE      GameService                          │  coordina: buscar partida, interpretar
│                                                   │  opción, delegar reglas, guardar
└───────────┬───────────────────────────┬───────────┘
            │                           │
┌───────────▼────────────┐   ┌──────────▼────────────────────┐
│ MODEL                  │   │ REPOSITORY                    │
│ Game (agregado, reglas)│   │ GameRepository (interfaz)     │
│ Room, Question, Option │   │ InMemoryGameRepository        │
│ OptionLetter, GameStatus│  │ QuestionBank (carga JSON)     │
│ RoomStatus, AnswerOutcome│ └───────────────────────────────┘
└────────────────────────┘
```

### 4.2 Responsabilidades por capa

**Controller** (`com.javasharks.escapethespecs.controller`)

- `GameController`: expone los 6 endpoints de la sección 5. Valida el formato de entrada
  (`@Valid` sobre `AnswerRequest`, UUID en la ruta), invoca `GameService`, convierte el resultado
  con `GameMapper` y fija el código HTTP. No contiene reglas de juego.
- `ApiExceptionHandler` (`@RestControllerAdvice`): traduce excepciones de dominio y de validación a
  Problem Details (RFC 9457) con un campo `code` estable (sección 5.3).
- `Utf8ResponseAdvice` (`@RestControllerAdvice`): declara `charset=UTF-8` en las respuestas JSON y
  Problem Details para que todos los clientes muestren bien los acentos (agregado en la convergencia,
  `analysis.md` §8, D2).

**Service** (`com.javasharks.escapethespecs.service`)

- `GameService`: casos de uso `startGame`, `getGame`, `getCurrentQuestion`, `submitAnswer`,
  `getRoom`, `getFinalResult`. Obtiene la partida del repositorio (o lanza `GameNotFoundException`),
  interpreta la opción con `OptionLetter.parse` y delega la regla en `Game`. Solo usa tipos del
  dominio; no importa nada de `org.springframework.web` ni de `jakarta.servlet`.

**Model** (`com.javasharks.escapethespecs.model`)

- `Game`: agregado con el estado de la partida y **todas** las reglas: responder, consumir
  intentos, completar sala, desbloquear, ganar, perder, rechazar respuestas fuera de turno.
  Sus métodos que leen o modifican estado están sincronizados (CLR-013).
- `Room`, `Question`, `Option`: banco de preguntas inmutable (`record`).
- `OptionLetter` (A–D, con interpretación tolerante, CLR-011), `GameStatus` (`IN_PROGRESS`, `WON`,
  `LOST`), `RoomStatus` (`COMPLETED`, `CURRENT`, `LOCKED`), `AnswerOutcome` (resultado de una
  respuesta procesada), `GameSnapshot` (lectura atómica del estado) y `RoomAccess` (sala con su
  estado).

**Componentes auxiliares**

- `dto`: `record`s de entrada y salida (sección 5.2). Ningún DTO de consulta tiene un campo para
  la clave de respuesta de la pregunta pendiente.
- `mapper`: `GameMapper` convierte Model → DTO y redacta los mensajes en español (CLR-015).
- `repository`: `GameRepository` (interfaz) e `InMemoryGameRepository`; `QuestionBank` carga y
  valida `question-bank.json` al iniciar (falla el arranque si el banco no tiene 5 salas × 3
  preguntas × 4 opciones con una correcta).
- `exception`: excepciones de dominio sin dependencia de HTTP (`GameNotFoundException`,
  `GameFinishedException`, `QuestionNotCurrentException`, `InvalidOptionException`,
  `RoomLockedException`, `RoomNotFoundException`, `GameNotFinishedException`).
- Metadatos OpenAPI: anotación `@OpenAPIDefinition` en `EscapeTheSpecsApplication` (sin paquete de configuración adicional; ver `analysis.md`, hallazgo C2).

### 4.3 Interacción principal: enviar una respuesta

```text
Cliente ── POST /api/v1/games/{id}/answers {questionId, option} ──► GameController
GameController ── @Valid AnswerRequest ──► (400 si falta un campo)
GameController ── submitAnswer(id, questionId, option) ──► GameService
GameService ── findById(id) ──► GameRepository  (404 si no existe)
GameService ── OptionLetter.parse(option) (400 si no es A–D)
GameService ── game.answer(questionId, letter) ──► Game   [sincronizado]
   Game: ¿terminada? → GameFinishedException (409)
   Game: ¿questionId ≠ actual? → QuestionNotCurrentException (409)
   Game: correcta → completa pregunta; si cierra sala → desbloquea y reinicia intentos;
         si era la 15 → WON
   Game: incorrecta → intentos − 1; si llega a 0 → LOST
   Game ── AnswerOutcome ──► GameService ── (Game, AnswerOutcome) ──► GameController
GameController ── GameMapper.toFeedback(...) ──► 200 AnswerFeedbackResponse
```

## 5. Contrato de la API

Prefijo `/api/v1`. JSON en `camelCase`. Detalle completo de campos y ejemplos en
`contracts/rest-api.md`; documentación interactiva en `/swagger-ui.html` y `/v3/api-docs`. Los DTOs
de respuesta describen cada campo con `@Schema`, cada respuesta de error tiene un ejemplo Problem
Details verificado contra la API real, y la especificación se exporta a `docs/openapi.json`
(T048–T050).

### 5.1 Endpoints

| Método y ruta | Propósito | Éxito | Errores | SPEC |
|---|---|---|---|---|
| `POST /api/v1/games` | Iniciar partida (también para una nueva) | 201 + `Location` + `StartGameResponse` | — | 001, 016 |
| `GET /api/v1/games/{gameId}` | Estado y progreso | 200 `GameResponse` | 400, 404 | 014, 019 |
| `GET /api/v1/games/{gameId}/current-question` | Pregunta actual | 200 `QuestionResponse` | 400, 404, 409 `GAME_FINISHED` | 003, 018 |
| `POST /api/v1/games/{gameId}/answers` | Responder la pregunta actual | 200 `AnswerFeedbackResponse` | 400 `INVALID_OPTION` / `VALIDATION_ERROR`, 404, 409 `GAME_FINISHED` / `QUESTION_NOT_CURRENT` | 004–010, 012, 013 |
| `GET /api/v1/games/{gameId}/rooms/{roomNumber}` | Estado de una sala | 200 `RoomResponse` | 400, 404 `ROOM_NOT_FOUND`, 409 `ROOM_LOCKED` | 011 |
| `GET /api/v1/games/{gameId}/result` | Resultado final | 200 `FinalResultResponse` | 400, 404, 409 `GAME_NOT_FINISHED` | 015 |

### 5.2 Mensajes

| DTO | Campos |
|---|---|
| `AnswerRequest` | `questionId` (obligatorio), `option` (obligatorio, A–D sin distinguir mayúsculas) |
| `StartGameResponse` | `game` (`GameResponse`), `currentQuestion` (`QuestionResponse`) |
| `GameResponse` | `gameId`, `status`, `currentRoom` (`number`, `name`, `theme`), `currentQuestionId`, `currentQuestionNumber`, `positionInRoom`, `remainingAttempts`, `completedQuestionIds`, `completedQuestionsCount`, `completedRoomsCount`, `lastAnswer` (`LastAnswerResponse` o `null`), `message` |
| `QuestionResponse` | `id`, `number`, `roomNumber`, `roomName`, `positionInRoom`, `statement`, `options` (`letter`, `text`) |
| `AnswerFeedbackResponse` | `gameId`, `questionId`, `selectedOption`, `correct`, `correctOption` (`letter`, `text`), `remainingAttempts`, `status`, `currentRoomNumber`, `currentQuestionId` (`null` si terminó), `completedRoomsCount`, `roomCompleted`, `message` |
| `LastAnswerResponse` | `questionId`, `selectedOption`, `correct`, `correctOption` |
| `RoomResponse` | `number`, `name`, `theme`, `status` (`COMPLETED`, `CURRENT`) |
| `FinalResultResponse` | `gameId`, `result` (`WON`, `LOST`), `completedRoomsCount`, `message` |

`lastAnswer` solo contiene una clave ya revelada por una respuesta procesada (CLR-005, RT-006.3).

### 5.3 Errores (Problem Details, RFC 9457)

Cuerpo: `type`, `title`, `status`, `detail`, `instance` y la propiedad adicional `code`.

| `code` | HTTP | Cuándo | SPEC / CLR |
|---|---|---|---|
| `INVALID_GAME_ID` | 400 | El identificador no tiene formato UUID | SPEC-019 / CLR-010 |
| `VALIDATION_ERROR` | 400 | Falta `questionId` u `option`, o el cuerpo no es JSON válido | SPEC-012 |
| `INVALID_OPTION` | 400 | La opción no es A, B, C ni D | SPEC-012 / CLR-001 |
| `GAME_NOT_FOUND` | 404 | No existe una partida con ese identificador | SPEC-019 |
| `ROOM_NOT_FOUND` | 404 | Número de sala fuera de 1–5 | SPEC-011 |
| `GAME_FINISHED` | 409 | Responder o pedir la pregunta actual de una partida `WON`/`LOST` | SPEC-003, SPEC-010 |
| `QUESTION_NOT_CURRENT` | 409 | `questionId` distinto de la pregunta actual | SPEC-012 / CLR-002 |
| `ROOM_LOCKED` | 409 | Consulta de una sala bloqueada | SPEC-011 / CLR-003 |
| `GAME_NOT_FINISHED` | 409 | Resultado final de una partida en curso | SPEC-015 / CLR-007 |

Las respuestas de error 409 sobre partidas terminadas incluyen además `gameStatus`, y las de
`QUESTION_NOT_CURRENT` incluyen `currentQuestionId`. Un número de sala que no es entero se
rechaza con `400 VALIDATION_ERROR`.

## 6. Diseño del dominio

Detalle en `data-model.md`. Resumen de la máquina de estados de `Game`:

```text
           start
             │
             ▼
     ┌──────────────┐ correcta (no última de sala)   → siguiente pregunta, intentos iguales
     │ IN_PROGRESS  │ correcta (última de sala 1–4)  → sala siguiente, intentos = 3
     │              │ incorrecta con intentos > 1    → intentos − 1, misma pregunta
     └──┬────────┬──┘
        │        │
correcta en      incorrecta con
pregunta 15      intentos = 1
        │        │
        ▼        ▼
     ┌─────┐  ┌──────┐
     │ WON │  │ LOST │   estados finales: rechazan respuestas (GAME_FINISHED)
     └─────┘  └──────┘
```

Identificadores de pregunta: `Q01` a `Q15`, en el orden del enunciado.

## 7. Trazabilidad SPEC → componentes → pruebas

| SPEC | Componentes principales | Pruebas previstas |
|---|---|---|
| 001 | `GameService.startGame`, `Game.start` | `GameTest`, `GameApiIntegrationTest` |
| 002 | `QuestionBank`, `question-bank.json` | `QuestionBankTest` |
| 003 | `Game.currentQuestion`, `GameController` | `GameTest`, `GameApiIntegrationTest` |
| 004, 005, 006, 007 | `Game.answer` | `GameTest` |
| 008, 009, 010 | `Game.answer` | `GameTest`, `GameApiIntegrationTest` |
| 011 | `Game.roomStatus`, `GameService.getRoom` | `GameTest`, `GameApiIntegrationTest` |
| 012 | `OptionLetter.parse`, `Game.answer`, `AnswerRequest` | `OptionLetterTest`, `GameTest`, `GameApiIntegrationTest` |
| 013 | `AnswerOutcome`, `GameMapper.toFeedback` | `GameApiIntegrationTest` |
| 014 | `GameMapper.toGameResponse` | `GameApiIntegrationTest` |
| 015 | `GameService.getFinalResult` | `GameServiceTest`, `GameApiIntegrationTest` |
| 016 | `GameService.startGame` | `GameServiceTest` |
| 017 | `InMemoryGameRepository`, sincronización de `Game` | `GameServiceTest` (concurrencia) |
| 018 | DTOs sin clave, `Game.answer` | `AnswerProtectionIntegrationTest` |
| 019 | `GameService`, `ApiExceptionHandler` | `GameApiIntegrationTest` |
| Constitución III | estructura de paquetes | `ArchitectureTest` |

## 8. Estrategia de pruebas

| Nivel | Alcance | Herramientas |
|---|---|---|
| Unitarias de dominio | Reglas de `Game`, `OptionLetter`, carga y validación del banco | JUnit 6, AssertJ |
| Servicio | Casos de uso, independencia de partidas, concurrencia (10 respuestas simultáneas; 50 partidas en paralelo) | JUnit 6, `ExecutorService` |
| Integración HTTP | Cada endpoint, códigos de estado, Problem Details, recorrido completo de victoria y derrota | Spring Boot Test + MockMvc |
| Protección de respuestas | Inspección del JSON de todas las consultas antes de responder en las 15 preguntas | MockMvc + Jackson |
| Arquitectura | `service` y `model` no importan `org.springframework.web` ni `jakarta.servlet`; `model` no importa Spring | lectura de fuentes en la prueba |

Convenciones: `@DisplayName("SPEC-xxx.n: ...")`, estructura Dado / Cuando / Entonces. Cobertura:
`jacoco:check` con mínimo 80 % de líneas en `model` y `service` ejecutado en `verify`.

## 9. Estructura del proyecto

### Documentación

```text
docs/                       # entregables SDD (versión oficial)
├── constitution.md  spec.md  clarifications.md  plan.md
├── tasks.md  analysis.md  validation.md
specs/001-escape-room-trivia-api/   # espacio de trabajo de Spec Kit
├── spec.md  clarifications.md  plan.md  research.md  data-model.md
├── quickstart.md  tasks.md  contracts/rest-api.md  checklists/
```

### Código fuente

```text
pom.xml  mvnw  mvnw.cmd  .mvn/wrapper/
src/main/java/com/javasharks/escapethespecs/
├── EscapeTheSpecsApplication.java   (incluye @OpenAPIDefinition)
├── controller/   GameController.java, ApiExceptionHandler.java, Utf8ResponseAdvice.java
├── service/      GameService.java
├── model/        Game.java, Room.java, Question.java, Option.java, OptionLetter.java,
│                 GameStatus.java, RoomStatus.java, AnswerOutcome.java
├── dto/          AnswerRequest.java, StartGameResponse.java, GameResponse.java,
│                 RoomSummaryResponse.java, QuestionResponse.java, OptionResponse.java,
│                 AnswerFeedbackResponse.java, LastAnswerResponse.java, RoomResponse.java,
│                 FinalResultResponse.java
├── mapper/       GameMapper.java
├── repository/   GameRepository.java, InMemoryGameRepository.java, QuestionBank.java
└── exception/    GameNotFoundException.java, GameFinishedException.java,
                  QuestionNotCurrentException.java, InvalidOptionException.java,
                  RoomLockedException.java, RoomNotFoundException.java,
                  GameNotFinishedException.java
src/main/resources/
├── application.properties
└── question-bank.json
src/test/java/com/javasharks/escapethespecs/
├── model/        GameTest.java, OptionLetterTest.java
├── repository/   QuestionBankTest.java
├── service/      GameServiceTest.java
├── controller/   GameApiIntegrationTest.java, AnswerProtectionIntegrationTest.java
├── architecture/ ArchitectureTest.java
└── support/      QuestionKey.java  (clave de respuestas para las pruebas)
```

**Decisión de estructura**: proyecto Maven de un solo módulo en la raíz del repositorio; las capas
MVC se separan por paquete. La interfaz gráfica opcional queda fuera de esta feature (CLR-016).

## 10. Re-verificación de la constitución después del diseño

Se revisó el diseño de las secciones 4 a 9 contra los principios I–VIII: todos los endpoints tienen
SPEC; ningún DTO de consulta tiene campo para la clave; el servicio no depende de HTTP; existe una
prueba por SPEC y una prueba de arquitectura; no se agregan dependencias fuera del stack. **Resultado:
cumple, sin excepciones.**

## 11. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Fuga de la clave en una consulta | DTOs sin campo de clave + `AnswerProtectionIntegrationTest` sobre las 15 preguntas |
| Condición de carrera en intentos | Métodos de `Game` sincronizados + prueba de 10 respuestas simultáneas |
| Texto del banco distinto del enunciado | Banco en JSON copiado literalmente + `QuestionBankTest` que verifica claves y estructura |
| Crecimiento de memoria con muchas partidas | Aceptado (CLR-014): uso local y de evaluación |
| Cambios de API en Spring Boot 4 / Jackson 3 | Stack verificado con proyecto de prueba (constitución, sección 4) |

## Seguimiento de complejidad

Sin violaciones de la constitución que justificar.
