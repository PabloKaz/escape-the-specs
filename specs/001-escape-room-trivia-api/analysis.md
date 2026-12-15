# Análisis de consistencia: Escape the Specs

**Feature**: `001-escape-room-trivia-api` | **Fecha**: 2026-12-15 | **Herramienta**: `/speckit-analyze`
(GitHub Spec Kit 1.5.2.dev0) con revisión del developer

**Artefactos analizados**: `constitution.md` v1.1.0, `spec.md` v1.1, `clarifications.md`,
`plan.md`, `data-model.md`, `contracts/rest-api.md`, `tasks.md` (47 tareas).

## 1. Método

El análisis se ejecutó en modo de solo lectura antes de implementar, con las seis pasadas de
detección de `/speckit-analyze`:

1. **Duplicación**: requerimientos casi idénticos.
2. **Ambigüedad**: adjetivos sin métrica y marcadores sin resolver.
3. **Subespecificación**: requerimientos sin resultado medible, tareas que mencionan componentes que
   no están en spec o plan.
4. **Alineación con la constitución**: elementos que contradicen un MUST. Por regla, todo conflicto
   con la constitución es **CRÍTICO**.
5. **Huecos de cobertura**: SPEC sin tarea, tareas sin SPEC, criterios de éxito sin trabajo
   asociado y campos restringidos de `data-model.md` sin cita explícita `Entity.field` en una tarea
   que los implemente.
6. **Inconsistencias**: terminología, entidades, orden de tareas y restricciones contradictorias.

Después del informe se aplicó la remediación (sección 5) y se repitió el análisis (sección 6).
El gate de la constitución (sección 7) exige 0 hallazgos CRÍTICOS antes de implementar.

## 2. Hallazgos

| ID | Categoría | Severidad | Ubicación | Resumen | Recomendación |
|---|---|---|---|---|---|
| C1 | Constitución | CRÍTICA | `constitution.md` §3.V y §6 (Git); `tasks.md` (todas) | La constitución exige identificadores de tarea `T-xxx` y da como ejemplo `feat(T-012)`; Spec Kit genera y procesa `T001`. Las tareas violan un MUST. | La nomenclatura es una convención, no un principio: enmendar la constitución (PATCH) para adoptar `Txxx`, el formato que procesa `/speckit-implement`. |
| C2 | Constitución | CRÍTICA | `plan.md` §4.2 y §9; `tasks.md` T004, T013 | El plan crea un paquete `config` con `OpenApiConfig`, que no está entre los componentes permitidos por el principio III (Controller, Service, Model, DTO, Mapper, Repository, manejador de errores). | No ampliar la arquitectura por una clase de metadatos: declarar `@OpenAPIDefinition` en la clase de arranque y eliminar el paquete `config`. |
| H1 | Cobertura | ALTA | `tasks.md` T007, T020; `data-model.md` | 14 campos restringidos sin cita explícita `Entity.field` en una tarea que los implemente: `Game.rooms`, `Room.number`, `Question.number`, `Question.roomNumber`, `Question.positionInRoom`, `Question.statement`, `Option.letter`, `Option.text` y los seis campos de `AnswerOutcome` salvo `correctOption`. | Agregar las citas en T007 (banco) y T020 (agregado y resultado). |
| M1 | Inconsistencia | MEDIA | `tasks.md` T019 (US1) vs T040 (US5) | T019 inspecciona el JSON de la consulta de sala, pero ese endpoint se implementa en T040, tres fases después: la prueba no puede ejecutarse en US1. | Limitar T019 a partida y pregunta actual, y mover la inspección de la sala a T038. |
| M2 | Constitución (gate sin tarea) | MEDIA | `constitution.md` §3.II; `tasks.md` | "La clave de respuesta MUST NOT registrarse en logs" no tiene tarea ni verificación. | Indicarlo en T023 (servicio) y verificarlo en T046 (validación). |
| M3 | Cobertura | MEDIA | `spec.md` SC-005; `tasks.md` | SC-005 (cada operación < 1 s) requiere evidencia y ninguna tarea la produce. | Medir duraciones en T039 (prueba de 50 partidas) y registrar tiempos en T045. |
| L1 | Subespecificación | BAJA | `plan.md` §5.2; `contracts/rest-api.md` §5 | `RoomResponse.questionCount` no está pedido por SPEC-011 (principio I: nada sin SPEC). | Quitar el campo. |
| L2 | Subespecificación | BAJA | `plan.md` §5.2 (`GameResponse.message`); `spec.md` SPEC-014 | El progreso incluye un mensaje para el jugador que SPEC-014 no menciona. | Incorporarlo a SPEC-014: RF-006 pide "informar" la victoria y la derrota, y el mensaje lo hace también al consultar. |
| L3 | Inconsistencia | BAJA | `quickstart.md` §3 | Los ejemplos usan `bash` y `jq`; el entorno de referencia del proyecto es Windows. | Incluir equivalentes en PowerShell en el README (T044). |

**Totales**: 2 críticos, 1 alto, 3 medios, 3 bajos. Sin duplicaciones ni ambigüedades sin
resolver: no quedan `[NEEDS CLARIFICATION]`, TODO ni adjetivos sin métrica.

## 3. Cobertura de requerimientos

| Requerimiento | ¿Tiene tarea? | Tareas (prueba / implementación) | Notas |
|---|---|---|---|
| SPEC-001 Inicio | Sí | T017, T018 / T020, T023, T024 | |
| SPEC-002 Banco de preguntas | Sí | T016 / T007, T009, T010 | |
| SPEC-003 Pregunta actual | Sí | T017, T018, T031 / T020, T024, T032 | |
| SPEC-004 Respuesta correcta | Sí | T017 / T020 | |
| SPEC-005 Completar sala | Sí | T025 / T027 | |
| SPEC-006 Respuesta incorrecta | Sí | T017 / T020 | |
| SPEC-007 Intentos por sala | Sí | T025 / T027 | |
| SPEC-008 Derrota | Sí | T029, T031 / T032, T033 | |
| SPEC-009 Victoria | Sí | T025, T026 / T027, T028 | |
| SPEC-010 Partida terminada | Sí | T029, T031 / T032 | |
| SPEC-011 Salas bloqueadas | Sí | T037, T038 / T040 | |
| SPEC-012 Validación de respuesta | Sí | T015, T037, T038 / T006, T040, T041 | |
| SPEC-013 Retroalimentación | Sí | T018, T026 / T022, T028 | |
| SPEC-014 Progreso | Sí | T034 / T022, T036 | |
| SPEC-015 Resultado final | Sí | T035 / T036 | |
| SPEC-016 Nueva partida | Sí | T030 / T023 | |
| SPEC-017 Independencia | Sí | T039 / T011, T020 | |
| SPEC-018 Protección de respuestas | Sí | T019, T038 / T021 | |
| SPEC-019 Partida inexistente | Sí | T038 / T012, T041 | |
| SC-001 Partida perfecta ≤ 17 interacciones | Sí | T026 | Recorrido HTTP completo |
| SC-002 Clave ausente antes de responder | Sí | T019, T038 | |
| SC-003 Orden y texto de las 15 preguntas | Sí | T016, T026 | |
| SC-004 50 partidas simultáneas | Sí | T039 | |
| SC-005 < 1 s por operación | Sí (tras M3) | T039, T045 | |
| SC-006 README en < 10 minutos | Sí | T044, T045 | |
| SC-007 Toda SPEC verificada | Sí | T046 | |

**Cobertura**: 19/19 SPEC y 7/7 criterios de éxito con tareas de prueba e implementación.
**Tareas sin requerimiento**: ninguna. Las de setup (T001–T004) y pulido (T042–T047) responden a la
constitución (stack, principios III y IV, sección 7) y al enunciado (README y entregables).

## 4. Cobertura de campos restringidos (`data-model.md`)

| Campo | Tareas que lo implementan (tras la remediación) | Notas |
|---|---|---|
| `Game.id`, `Game.currentQuestionIndex`, `Game.remainingAttempts`, `Game.completedQuestionIds` | T020 | |
| `Game.rooms` | T020 | Agregado en la remediación (H1) |
| `Game.status` | T005, T027, T032 | |
| `Game.currentRoomIndex`, `Game.completedRoomsCount` | T027 | |
| `Game.lastAnswer` | T036 | |
| `Room.number` | T007 | Agregado (H1) |
| `Room.name`, `Room.theme` | T009 | |
| `Room.questions` | T007 | |
| `Question.id` | T009 | |
| `Question.number`, `Question.roomNumber`, `Question.positionInRoom`, `Question.statement` | T007 | Agregados (H1) |
| `Question.options`, `Question.correctLetter` | T007 | |
| `Option.letter`, `Option.text` | T007 | Agregados (H1) |
| `AnswerOutcome.correctOption` | T020 | |
| `AnswerOutcome.questionId`, `.selectedLetter`, `.correct`, `.remainingAttempts`, `.statusAfter`, `.roomCompleted` | T020 | Agregados (H1) |

Sin contradicciones entre las restricciones escritas en las tareas y las de `data-model.md`.

## 5. Remediación aplicada

El informe es de solo lectura; la remediación se aplicó después como cambios explícitos y
trazables. La aprobación de las correcciones fue delegada por el responsable del proyecto.

| Hallazgo | Cambio | Artefacto |
|---|---|---|
| C1 | Enmienda PATCH 1.1.0 → 1.1.1: identificadores de tarea `Txxx` y ejemplo de commit `feat(T012)` | `constitution.md` |
| C2 | Metadatos OpenAPI con `@OpenAPIDefinition` en la clase de arranque; se elimina el paquete `config` | `plan.md` §4.2 y §9; `tasks.md` T004, T013 |
| H1 | Citas `data-model.md: Entity.field` completas | `tasks.md` T007, T020 |
| M1 | La inspección de la sala pasa de T019 a T038 | `tasks.md` |
| M2 | "sin registrar la clave en logs" en T023; verificación en T046 | `tasks.md` |
| M3 | Medición de duraciones en T039 y registro de tiempos en T045 | `tasks.md` |
| L1 | Se elimina `questionCount` de `RoomResponse` | `plan.md` §5.2; `contracts/rest-api.md` §5 |
| L2 | SPEC-014 incluye un mensaje para el jugador (spec v1.2) | `spec.md` |
| L3 | El README incluirá ejemplos en PowerShell | `tasks.md` T044 |

## 6. Re-análisis después de la remediación

| Severidad | Antes | Después |
|---|---|---|
| CRÍTICA | 2 | 0 |
| ALTA | 1 | 0 |
| MEDIA | 3 | 0 |
| BAJA | 3 | 0 |

- Cobertura de SPEC: 19/19 (100 %). Criterios de éxito: 7/7.
- Campos restringidos citados: 29/29.
- Principios de la constitución: I–VIII alineados; sin violaciones en el seguimiento de complejidad.

## 7. Gate de implementación

**Resultado**: APROBADO. No quedan hallazgos críticos (constitución, sección 7, gate 2). Se puede
ejecutar `/speckit-implement`.

## 8. Análisis posterior a la implementación (convergencia)

Al terminar T001–T043 se comparó el código con `spec.md`, `plan.md`, `data-model.md` y
`contracts/rest-api.md` (flujo de `/speckit-converge`). No quedó trabajo especificado sin construir,
por lo que no se agregaron tareas. Sí aparecieron cuatro diferencias entre lo planificado y lo
construido. Ninguna agrega comportamiento de juego; todas se documentaron en el artefacto que
correspondía, como exige el principio I.

| ID | Divergencia | Origen | Decisión | Artefactos actualizados |
|---|---|---|---|---|
| D1 | `AnswerOutcome` tiene tres campos más (`currentRoom`, `currentQuestionId`, `completedRoomsCount`) y el modelo agrega `GameSnapshot` y `RoomAccess` | Leer el estado posterior a una respuesta y el progreso en una sola operación sincronizada (CLR-013); de otro modo, una respuesta concurrente podía mezclarse entre dos lecturas | Mantener: son lecturas del estado ya especificado, sin reglas nuevas | `data-model.md`, `plan.md` §4.2 |
| D2 | `Utf8ResponseAdvice` en el paquete `controller` | La ejecución manual del quickstart (T045) en Windows PowerShell 5.1 mostró los acentos mal decodificados: las respuestas no declaraban `charset` | Corregir con prueba primero (`responsesDeclareUtf8`). Es un componente de la capa Controller, permitido por el principio III | `plan.md` §4.2 y §9, `contracts/rest-api.md` §7, `validation.md` §5 |
| D3 | Los errores `QUESTION_NOT_CURRENT` incluyen `currentQuestionId` | Ayuda al cliente a recuperarse sin otra consulta; el valor no revela ninguna clave | Mantener y documentar | `plan.md` §5.3, `contracts/rest-api.md` §4 |
| D4 | Un número de sala no entero (`/rooms/tres`) devuelve `400 VALIDATION_ERROR`; el mensaje de victoria es "¡Correcto! ¡Escapaste del laboratorio! Completaste las 5 salas." | El plan no cubría el primer caso; el texto del contrato era un ejemplo | Documentar el comportamiento real | `plan.md` §5.3, `contracts/rest-api.md` §4 y §7 |

**Verificación posterior**: `./mvnw verify` con 119 pruebas sin fallos; 48 / 48 criterios de
aceptación con prueba; cobertura de líneas de 94,4 % en `model` y 100 % en `service`. Detalle en
`validation.md`.

**Estado final**: 0 hallazgos críticos, 0 altos, 0 medios y 0 bajos abiertos.

## 9. Mejora posterior: documentación OpenAPI (T048–T050)

Después de la entrega inicial se revisó la documentación de Swagger. Faltaban descripciones en los
DTOs de respuesta, ejemplos de los errores y una copia del contrato que se pudiera leer sin
levantar la API. Antes de implementar se registraron T048–T050 en `tasks.md`. Los cambios no
modifican el comportamiento: solo anotaciones OpenAPI, dos pruebas en `GameApiIntegrationTest`,
`OpenApiContractTest` y `docs/openapi.json`. Para evitar que la documentación se desactualice:

- Los ejemplos de error se comparan campo por campo con las respuestas reales de la API.
- `OpenApiContractTest` falla si `docs/openapi.json` difiere de lo que publica la aplicación.

Resultado: 122 pruebas sin fallos y la misma cobertura. No se encontraron hallazgos nuevos.