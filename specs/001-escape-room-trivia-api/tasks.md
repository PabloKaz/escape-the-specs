---
description: "Lista de tareas de implementación de la feature 001-escape-room-trivia-api"
---

# Tareas: Escape the Specs — API REST de trivia en formato sala de escape

**Entrada**: documentos de diseño de `specs/001-escape-room-trivia-api/` (`plan.md`, `spec.md`,
`clarifications.md`, `data-model.md`, `contracts/rest-api.md`, `research.md`, `quickstart.md`)

**Pruebas**: obligatorias (constitución, principio IV; RT-005). Dentro de cada historia, las
pruebas se escriben primero y deben fallar antes de implementar.

**Organización**: por historia de usuario, en el orden de prioridad de la spec. Cada tarea indica
las SPEC que implementa o verifica y su archivo.

## Formato: `[ID] [P?] [Historia] Descripción`

- **[P]**: se puede ejecutar en paralelo (archivos distintos, sin dependencias pendientes).
- **[USn]**: historia de usuario de `spec.md` a la que pertenece.
- Rutas: `src/main/java/com/javasharks/escapethespecs/` se abrevia `main/` y
  `src/test/java/com/javasharks/escapethespecs/` se abrevia `test/`.

---

## Fase 1: Setup (infraestructura compartida)

**Propósito**: proyecto Maven con el stack de la constitución (sección 4).

- [X] T001 Generar el proyecto Maven (Spring Boot 4.2.0, Java 17, `spring-boot-starter-webmvc`, `spring-boot-starter-validation` y sus starters de test) con Maven Wrapper 3.10.2 en `pom.xml`, `mvnw`, `mvnw.cmd` y `.mvn/wrapper/maven-wrapper.properties`
- [X] T002 Agregar springdoc-openapi 3.3.0 y JaCoCo 0.8.16 (`prepare-agent`, `report` y `check` con mínimo 0.80 de líneas en los paquetes `model` y `service`) en `pom.xml`
- [X] T003 [P] Configurar nombre de la aplicación, puerto 8080, codificación UTF-8 y rutas de springdoc (`/v3/api-docs`, `/swagger-ui.html`) en `src/main/resources/application.properties`
- [X] T004 [P] Crear la clase de arranque en `main/EscapeTheSpecsApplication.java` y los paquetes `controller`, `service`, `model`, `dto`, `mapper`, `repository`, `exception` (plan.md §9)

---

## Fase 2: Fundacional (prerrequisitos bloqueantes)

**Propósito**: dominio básico, banco de preguntas, repositorio y manejo de errores, que todas las
historias necesitan.

**⚠️ CRÍTICO**: ninguna historia comienza hasta completar esta fase.

- [X] T005 [P] Crear los enums `GameStatus` (`IN_PROGRESS`, `WON`, `LOST`) y `RoomStatus` (`COMPLETED`, `CURRENT`, `LOCKED`) en `main/model/GameStatus.java` y `main/model/RoomStatus.java` (data-model.md: Game.status, Enumeraciones)
- [X] T006 [P] Crear `OptionLetter` (A–D) con `parse(String)` que normaliza espacios y mayúsculas y rechaza otros valores con `InvalidOptionException` en `main/model/OptionLetter.java` (data-model.md: OptionLetter.parse; CLR-001, CLR-011; SPEC-012)
- [X] T007 [P] Crear los records inmutables `Option`, `Question` (incluye `correctLetter`) y `Room` con validación de invariantes (4 opciones A–D, 3 preguntas por sala) en `main/model/Option.java`, `main/model/Question.java`, `main/model/Room.java` (data-model.md: Option.letter, Option.text, Question.number, Question.roomNumber, Question.positionInRoom, Question.statement, Question.options, Question.correctLetter, Room.number, Room.questions; SPEC-002)
- [X] T008 [P] Crear las excepciones de dominio sin dependencias HTTP: `GameNotFoundException`, `GameFinishedException`, `QuestionNotCurrentException`, `InvalidOptionException`, `RoomLockedException`, `RoomNotFoundException`, `GameNotFinishedException` en `main/exception/` (plan.md §5.3)
- [X] T009 [P] Transcribir literalmente las 15 preguntas, opciones y claves de la sección 5 del enunciado, con ids `Q01`–`Q15` y nombres y temáticas de sala de la sección 3.1, en `src/main/resources/question-bank.json` (data-model.md: Question.id, Room.name, Room.theme; SPEC-002)
- [X] T010 Implementar `QuestionBank`, que carga `question-bank.json` al iniciar, construye `Room`/`Question` y falla el arranque si no hay 5 salas × 3 preguntas × 4 opciones con una correcta, en `main/repository/QuestionBank.java` (depende de T007, T009; SPEC-002)
- [X] T011 [P] Crear la interfaz `GameRepository` (`save`, `findById`) y su implementación `InMemoryGameRepository` sobre `ConcurrentHashMap<UUID, Game>` en `main/repository/GameRepository.java` y `main/repository/InMemoryGameRepository.java` (research.md R-02; SPEC-017)
- [X] T012 Implementar `ApiExceptionHandler` (`@RestControllerAdvice`) que traduce cada excepción de dominio y los errores de validación a `ProblemDetail` con `type`, `title`, `detail`, `instance` y `code`, en `main/controller/ApiExceptionHandler.java` (depende de T008; plan.md §5.3)
- [X] T013 Declarar los metadatos OpenAPI (título, versión, descripción) con `@OpenAPIDefinition` en `main/EscapeTheSpecsApplication.java` (analysis.md C2)
- [X] T014 [P] Crear el soporte de pruebas `QuestionKey` con la clave de respuestas del Anexo A de la spec en `test/support/QuestionKey.java`
- [X] T015 [P] Escribir `OptionLetterTest` (SPEC-012.1, SPEC-012.4: opción inválida, minúsculas y espacios) en `test/model/OptionLetterTest.java`
- [X] T016 Escribir `QuestionBankTest` (SPEC-002.1, SPEC-002.2, SPEC-002.3: estructura, claves contra el Anexo A, ids únicos) en `test/repository/QuestionBankTest.java` (depende de T010, T014)

**Checkpoint**: banco cargado y validado; base lista para las historias.

---

## Fase 3: Historia 1 — Jugar una pregunta (P1) 🎯 MVP

**Objetivo**: iniciar partida, ver la pregunta actual y responderla con retroalimentación.

**Prueba independiente**: iniciar una partida, consultar Q01, responder bien en una partida y mal
en otra, y comprobar la retroalimentación (SPEC-001, 003, 004, 006, 013, 018).

### Pruebas de la historia 1

- [X] T017 [US1] Escribir en `GameTest` los casos de inicio, pregunta actual, respuesta correcta y respuesta incorrecta dentro de la sala (SPEC-001.1, SPEC-003.1, SPEC-004.1, SPEC-004.2, SPEC-006.1, SPEC-006.2) en `test/model/GameTest.java`
- [X] T018 [P] [US1] Escribir en `GameApiIntegrationTest` los casos `POST /games` (201, `Location`, estado inicial), `GET current-question` y `POST answers` con retroalimentación completa (SPEC-001.1, SPEC-001.2, SPEC-001.3, SPEC-003.1, SPEC-013.1) en `test/controller/GameApiIntegrationTest.java`
- [X] T019 [P] [US1] Escribir `AnswerProtectionIntegrationTest`: recorrer las 15 preguntas inspeccionando el JSON de partida y de pregunta actual antes de cada respuesta; enviar un campo extra que afirme la correcta; verificar que la retroalimentación revela solo la clave de la pregunta respondida (SPEC-018.1, SPEC-018.2, SPEC-018.3) en `test/controller/AnswerProtectionIntegrationTest.java`

### Implementación de la historia 1

- [X] T020 [US1] Implementar el agregado `Game` (creación con UUID, sala 1, pregunta 1, 3 intentos; `currentQuestion()`; `answer()` para acierto y error dentro de la sala, métodos sincronizados) y el record `AnswerOutcome` en `main/model/Game.java` y `main/model/AnswerOutcome.java` (data-model.md: Game.id, Game.rooms, Game.currentQuestionIndex, Game.remainingAttempts, Game.completedQuestionIds, AnswerOutcome.questionId, AnswerOutcome.selectedLetter, AnswerOutcome.correct, AnswerOutcome.correctOption, AnswerOutcome.remainingAttempts, AnswerOutcome.statusAfter, AnswerOutcome.roomCompleted; SPEC-001, 003, 004, 006)
- [X] T021 [P] [US1] Crear los DTOs `AnswerRequest` (`@NotBlank questionId`, `@NotBlank option`), `StartGameResponse`, `GameResponse`, `RoomSummaryResponse`, `QuestionResponse`, `OptionResponse`, `AnswerFeedbackResponse` y `LastAnswerResponse` como records sin campo de clave en los DTOs de consulta, en `main/dto/` (plan.md §5.2; SPEC-013, SPEC-018)
- [X] T022 [US1] Implementar `GameMapper` (Model → DTO) con los mensajes en español para inicio, acierto y error en `main/mapper/GameMapper.java` (CLR-012, CLR-015; SPEC-013)
- [X] T023 [US1] Implementar `GameService` con `startGame`, `getGame`, `getCurrentQuestion` y `submitAnswer` (interpreta la opción con `OptionLetter.parse`, delega en `Game`, guarda; sin registrar la clave de respuesta en logs, constitución II) en `main/service/GameService.java` (SPEC-001, 003, 004, 006, 012)
- [X] T024 [US1] Implementar `GameController` con `POST /api/v1/games`, `GET /api/v1/games/{gameId}`, `GET /api/v1/games/{gameId}/current-question` y `POST /api/v1/games/{gameId}/answers`, documentados con OpenAPI, en `main/controller/GameController.java` (contracts/rest-api.md §1–4)

**Checkpoint**: la historia 1 funciona y se prueba sola (MVP).

---

## Fase 4: Historia 2 — Atravesar las cinco salas y escapar (P1)

**Objetivo**: desbloqueo de salas, intentos por sala y victoria.

**Prueba independiente**: partida perfecta de 15 respuestas correctas que termina en `WON`
(SPEC-005, 007, 009).

### Pruebas de la historia 2

- [X] T025 [US2] Agregar a `GameTest` los casos de completar sala, desbloqueo, reinicio de intentos, ejemplo de RF-005 y victoria (SPEC-005.1, SPEC-005.2, SPEC-007.1, SPEC-007.2, SPEC-009.1, SPEC-009.2) en `test/model/GameTest.java`
- [X] T026 [P] [US2] Agregar a `GameApiIntegrationTest` el recorrido completo de victoria por HTTP y la retroalimentación al completar una sala (SPEC-009.1, SPEC-013.2) en `test/controller/GameApiIntegrationTest.java`

### Implementación de la historia 2

- [X] T027 [US2] Completar `Game.answer` con el cierre de sala (sala completada, avance de sala, intentos = 3) y la victoria en la pregunta 15 en `main/model/Game.java` (data-model.md: Game.currentRoomIndex, Game.completedRoomsCount, Game.status; SPEC-005, 007, 009)
- [X] T028 [US2] Agregar a `GameMapper` los mensajes de sala completada y de victoria en `main/mapper/GameMapper.java` (SPEC-009, SPEC-013.2)

**Checkpoint**: historias 1 y 2 funcionan; se puede ganar.

---

## Fase 5: Historia 3 — Perder y volver a intentar (P2)

**Objetivo**: derrota al agotar intentos, rechazo de respuestas en partidas terminadas y partida
nueva.

**Prueba independiente**: tres errores en una sala → `LOST`; responder después → rechazo; iniciar
otra partida → estado inicial (SPEC-008, 010, 016).

### Pruebas de la historia 3

- [X] T029 [US3] Agregar a `GameTest` los casos de derrota y de rechazo de respuestas en partidas `WON` y `LOST` (SPEC-008.1, SPEC-008.2, SPEC-010.1, SPEC-010.2) en `test/model/GameTest.java`
- [X] T030 [P] [US3] Escribir en `GameServiceTest` los casos de partida nueva tras una derrota y consulta de la partida anterior (SPEC-016.1, SPEC-016.2) en `test/service/GameServiceTest.java`
- [X] T031 [P] [US3] Agregar a `GameApiIntegrationTest` el recorrido de derrota, la respuesta sobre partida terminada (409 `GAME_FINISHED`) y la pregunta actual de una partida terminada (SPEC-008.1, SPEC-010.1, SPEC-003.3) en `test/controller/GameApiIntegrationTest.java`

### Implementación de la historia 3

- [X] T032 [US3] Completar `Game.answer` con la derrota al llegar a 0 intentos y el rechazo de respuestas y de `currentQuestion()` en partidas terminadas en `main/model/Game.java` (data-model.md: Game.status, Game.remainingAttempts; SPEC-008, 010, 003.3)
- [X] T033 [US3] Agregar a `GameMapper` el mensaje de derrota y a `ApiExceptionHandler` la propiedad `gameStatus` en los errores `GAME_FINISHED` en `main/mapper/GameMapper.java` y `main/controller/ApiExceptionHandler.java` (SPEC-008, SPEC-010)

**Checkpoint**: reglas de fin de partida completas.

---

## Fase 6: Historia 4 — Consultar progreso y resultado (P2)

**Objetivo**: progreso fiel en cada operación y resultado final.

**Prueba independiente**: varias respuestas con consulta de progreso después de cada una; al
terminar, consulta del resultado (SPEC-014, 015).

### Pruebas de la historia 4

- [X] T034 [US4] Agregar a `GameApiIntegrationTest` los casos de progreso: campos, consistencia con la retroalimentación tras cada respuesta y `lastAnswer` (SPEC-014.1, SPEC-014.2, SPEC-014.3) en `test/controller/GameApiIntegrationTest.java`
- [X] T035 [P] [US4] Agregar a `GameServiceTest` y `GameApiIntegrationTest` el resultado final ganado, perdido y en curso (SPEC-015.1, SPEC-015.2, SPEC-015.3) en `test/service/GameServiceTest.java` y `test/controller/GameApiIntegrationTest.java`

### Implementación de la historia 4

- [X] T036 [US4] Implementar `GameService.getFinalResult` (rechaza en curso con `GameNotFinishedException`), el DTO `FinalResultResponse`, su mapeo y `GET /api/v1/games/{gameId}/result` en `main/service/GameService.java`, `main/dto/FinalResultResponse.java`, `main/mapper/GameMapper.java` y `main/controller/GameController.java` (data-model.md: Game.lastAnswer, Game.completedRoomsCount; CLR-005, CLR-007; SPEC-014, 015)

**Checkpoint**: todas las consultas obligatorias disponibles.

---

## Fase 7: Historia 5 — Integridad del juego (P3)

**Objetivo**: salas bloqueadas inaccesibles, validación de respuestas, partidas independientes y
partidas inexistentes.

**Prueba independiente**: consultar una sala bloqueada, enviar opciones y preguntas inválidas,
operar sobre partidas inexistentes e intercalar partidas (SPEC-011, 012, 017, 019).

### Pruebas de la historia 5

- [X] T037 [US5] Agregar a `GameTest` los casos de estado de salas y de respuesta a una pregunta que no es la actual (SPEC-011.1, SPEC-011.2, SPEC-012.2, SPEC-012.3) en `test/model/GameTest.java`
- [X] T038 [P] [US5] Agregar a `GameApiIntegrationTest` los casos de sala bloqueada (409), sala completada y en curso, sala inexistente (404), opción inválida (400), pregunta no vigente (409), campos faltantes (400), partida inexistente (404) e identificador inválido (400), y que la respuesta de la consulta de sala no contiene ninguna clave (SPEC-011.1–011.3, SPEC-012.1–012.4, SPEC-018.1, SPEC-019.1, SPEC-019.2) en `test/controller/GameApiIntegrationTest.java`
- [X] T039 [P] [US5] Agregar a `GameServiceTest` la independencia entre partidas, 10 respuestas simultáneas a una partida y 50 partidas completas en paralelo, midiendo que la duración media por operación sea < 1 s (SPEC-017.1, SPEC-017.2, SPEC-017.3, SC-004, SC-005) en `test/service/GameServiceTest.java`

### Implementación de la historia 5

- [X] T040 [US5] Implementar `Game.roomStatus`, la validación de pregunta vigente en `Game.answer`, `GameService.getRoom`, el DTO `RoomResponse` y `GET /api/v1/games/{gameId}/rooms/{roomNumber}` en `main/model/Game.java`, `main/service/GameService.java`, `main/dto/RoomResponse.java`, `main/mapper/GameMapper.java` y `main/controller/GameController.java` (CLR-002, CLR-003; SPEC-011, 012)
- [X] T041 [US5] Completar `ApiExceptionHandler` con identificador de partida inválido (`INVALID_GAME_ID`) y cuerpo inválido o campos faltantes (`VALIDATION_ERROR`) en `main/controller/ApiExceptionHandler.java` (CLR-010; SPEC-012, 019)

**Checkpoint**: las 19 SPEC están implementadas.

---

## Fase 8: Pulido y transversales

- [X] T042 [P] Escribir `ArchitectureTest`, que falla si `model` o `service` importan `org.springframework.web` o `jakarta.servlet`, o si `model` importa cualquier paquete de Spring, en `test/architecture/ArchitectureTest.java` (constitución III; research.md R-10)
- [X] T043 Ejecutar `./mvnw verify`, revisar el reporte de JaCoCo y cubrir los huecos hasta cumplir el 80 % de líneas en `model` y `service` (constitución IV)
- [X] T044 [P] Redactar `README.md` en la raíz: descripción, requisitos, compilar, ejecutar, probar, jugar con Swagger, curl y PowerShell (`Invoke-RestMethod`), mapa de la documentación SDD y estructura del código (analysis.md L3)
- [X] T045 Ejecutar los escenarios de `quickstart.md` contra la aplicación levantada y registrar la evidencia, incluidos los tiempos de respuesta (SC-005, SC-006)
- [X] T046 Redactar `docs/validation.md` con la matriz RF → SPEC → Tarea → Prueba → Resultado, los resultados de Surefire y JaCoCo, la evidencia de T045 y la verificación de que la clave de respuesta no se registra en logs (constitución II)
- [X] T047 Sincronizar los artefactos de `specs/001-escape-room-trivia-api/` con `docs/` y marcar las tareas completadas (constitución, sección 7)

### Mejora de la documentación OpenAPI (agregada después de la entrega inicial)

Origen: revisión de la documentación de Swagger. No cambia el comportamiento de la API; mejora el
contrato publicado (RF-009, constitución sección 4).

- [X] T048 [P] Describir con `@Schema` (descripción y ejemplo por campo) los DTOs de respuesta `StartGameResponse`, `GameResponse`, `RoomSummaryResponse`, `QuestionResponse`, `OptionResponse`, `AnswerFeedbackResponse`, `LastAnswerResponse`, `RoomResponse` y `FinalResultResponse` en `main/dto/` (plan.md §5.2; SPEC-013, SPEC-014, SPEC-015)
- [X] T049 Documentar en `GameController` los ejemplos Problem Details de cada código de error con `@ExampleObject`, y agregar a `GameApiIntegrationTest` la verificación de que `/v3/api-docs` publica esos ejemplos y los esquemas de respuesta, en `main/controller/GameController.java` y `test/controller/GameApiIntegrationTest.java` (plan.md §5.3)
- [X] T050 Exportar la especificación generada a `docs/openapi.json` y agregar `OpenApiContractTest`, que falla si el archivo no coincide con lo que publica la aplicación (se regenera con `-Dopenapi.export=true`), en `test/controller/OpenApiContractTest.java` y `docs/openapi.json` (contracts/rest-api.md)

---

## Dependencias y orden de ejecución

### Dependencias entre fases

- **Setup (fase 1)**: sin dependencias.
- **Fundacional (fase 2)**: depende de la fase 1; bloquea todas las historias.
- **Historias (fases 3–7)**: dependen de la fase 2. Como todas modifican `Game.java`,
  `GameMapper.java` y `GameController.java`, se implementan en orden de prioridad:
  US1 → US2 → US3 → US4 → US5.
- **Pulido (fase 8)**: depende de las historias completas.

### Dependencias entre historias

- **US1 (P1)**: solo de la fase 2. Es el MVP.
- **US2 (P1)**: extiende `Game.answer` de US1; se prueba sola con una partida perfecta.
- **US3 (P2)**: extiende `Game.answer` de US1; se prueba sola con una partida perdida.
- **US4 (P2)**: usa el estado que producen US1–US3; agrega solo consultas.
- **US5 (P3)**: agrega validaciones y la consulta de salas sobre US1.

### Dentro de cada historia

- Pruebas primero (deben fallar), luego modelo, servicio, mapper y controlador.
- Commit por tarea o grupo lógico, referenciando el ID (por ejemplo `feat(T020): ... [SPEC-004]`).

### Oportunidades de paralelismo

- Fase 1: T003 y T004.
- Fase 2: T005, T006, T007, T008, T009, T011, T014 y T015.
- En cada historia, las pruebas de integración y de servicio marcadas [P] pueden escribirse a la
  vez que la prueba de dominio, porque están en archivos distintos.

## Ejemplo de paralelismo: historia 1

```text
Tarea: "GameApiIntegrationTest: inicio, pregunta actual y respuesta" (T018)
Tarea: "AnswerProtectionIntegrationTest: protección de la clave" (T019)
Tarea: "DTOs de la historia 1 en main/dto/" (T021)
```

## Estrategia de implementación

### MVP primero

1. Fases 1 y 2.
2. Fase 3 (US1): iniciar, ver pregunta, responder.
3. **Validar**: `./mvnw verify` y prueba manual con Swagger UI.

### Entrega incremental

1. US1 → MVP jugable de una sala.
2. US2 → se puede ganar.
3. US3 → se puede perder y reintentar.
4. US4 → progreso y resultado completos.
5. US5 → integridad y robustez.
6. Pulido → arquitectura verificada, cobertura, README y validación.

## Notas

- 50 tareas: 4 de setup, 12 fundacionales, 8 (US1), 4 (US2), 5 (US3), 3 (US4), 5 (US5),
  6 de pulido y 3 de documentación OpenAPI (T048–T050). Revisadas tras `analysis.md` (hallazgos C2, H1, M1, M2, M3 y L3).
- Cada SPEC tiene al menos una tarea de prueba y una de implementación (ver `docs/analysis.md`).
