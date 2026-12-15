# Validación: Escape the Specs

**Feature**: `001-escape-room-trivia-api` | **Fecha**: 2026-12-15 | **Versión validada**: 1.0.0
**Constitución**: v1.1.1 | **Spec**: v1.2

Este documento demuestra que la implementación cumple la especificación. Cada requerimiento del
enunciado se sigue hasta sus especificaciones, las tareas que las implementan, las pruebas que las
verifican y el resultado obtenido (constitución, principio V, y sección 8, Definition of Done).

## 1. Resumen

| Verificación | Resultado |
|---|---|
| Build completo (`./mvnw verify`) | **BUILD SUCCESS** |
| Pruebas automatizadas | **122 ejecutadas, 0 fallos, 0 errores, 0 omitidas** |
| Criterios de aceptación con prueba | **48 / 48** (SPEC-001.1 a SPEC-019.2) |
| Especificaciones verificadas | **19 / 19** |
| Criterios de éxito | **7 / 7** (sección 5) |
| Cobertura de líneas, `model` / `service` | **94,4 % / 100 %** (mínimo exigido: 80 %, gate `jacoco:check`) |
| Cobertura total | 96,9 % de líneas, 82,6 % de ramas |
| Separación MVC | `ArchitectureTest`: 6 / 6 |
| Escenarios manuales del quickstart contra la aplicación levantada | 8 / 8 |
| Clave de respuesta ausente de los logs (constitución II) | Verificado (sección 6) |
| Documentación OpenAPI | Esquemas descritos, ejemplos de los 9 códigos de error verificados contra la API real, `docs/openapi.json` sincronizado (T048–T050) |
| Tareas | 50 / 50 completadas |

## 2. Entorno

| Elemento | Valor |
|---|---|
| Sistema | Windows 10 Pro 10.0.19045 |
| JDK | Oracle JDK 17.0.12 |
| Build | Maven 3.10.2 (Maven Wrapper 3.3.4) |
| Framework | Spring Boot 4.2.0 (Spring Framework 7.1.0, Tomcat 11.0.27) |
| Pruebas | JUnit Jupiter 6.1.3, AssertJ 3.27.7, Spring MockMvc |
| Cobertura | JaCoCo 0.8.16 |

Comando ejecutado: `./mvnw verify` (en Windows: `.\mvnw.cmd verify`).

## 3. Matriz de trazabilidad: requerimiento → SPEC → tarea → prueba → resultado

Rutas de prueba abreviadas: `GameTest` = `src/test/java/.../model/GameTest.java`, y así para
`OptionLetterTest`, `QuestionBankTest` (`repository`), `GameServiceTest` (`service`),
`GameApiIntegrationTest` y `AnswerProtectionIntegrationTest` (`controller`) y `ArchitectureTest`
(`architecture`). Cada prueba lleva en su `@DisplayName` el criterio que verifica.

| Requerimiento | SPEC | Tareas | Pruebas (criterios verificados) | Resultado |
|---|---|---|---|---|
| RF-001 Inicio de partida | SPEC-001 | T017, T018, T020, T023, T024 | `GameTest` (001.1), `GameApiIntegrationTest` (001.1, 001.2), `GameServiceTest` (001.3) | ✅ |
| RF-002, RF-003 Estructura y banco | SPEC-002 | T007, T009, T010, T016 | `QuestionBankTest` (002.1, 002.2, 002.3 y banco inválido) | ✅ |
| RF-002, RF-003 Pregunta actual | SPEC-003 | T017, T018, T024, T031, T032 | `GameTest` (003.1, 003.2, 003.3), `GameApiIntegrationTest` (003.1, 003.2, 003.3), `GameServiceTest` (003.3) | ✅ |
| RF-004, RF-005 Respuesta correcta | SPEC-004 | T017, T020 | `GameTest` (004.1, 004.2), `GameApiIntegrationTest` (004.1) | ✅ |
| RF-002, RF-005 Completar sala | SPEC-005 | T025, T027 | `GameTest` (005.1, 005.2) | ✅ |
| RF-004, RF-005 Respuesta incorrecta | SPEC-006 | T017, T020 | `GameTest` (006.1, 006.2) | ✅ |
| RF-005 Intentos por sala | SPEC-007 | T025, T027 | `GameTest` (007.1: ejemplo de RF-005, 007.2) | ✅ |
| RF-005, RF-006 Derrota | SPEC-008 | T029, T031, T032, T033 | `GameTest` (008.1, 008.2), `GameApiIntegrationTest` (008.1, 008.2) | ✅ |
| RF-006 Victoria | SPEC-009 | T025, T026, T027, T028 | `GameTest` (009.1, 009.2), `GameApiIntegrationTest` (009.1, 009.2) | ✅ |
| RF-006 Partida terminada | SPEC-010 | T029, T031, T032 | `GameTest` (010.1, 010.2), `GameApiIntegrationTest` (010.1, 010.2) | ✅ |
| RF-002 Salas bloqueadas | SPEC-011 | T037, T038, T040 | `GameTest` (011.1, 011.2, 011.3), `GameApiIntegrationTest` (011.1, 011.2, 011.3), `GameServiceTest` (011.2) | ✅ |
| RF-002, RF-004 Validación | SPEC-012 | T006, T015, T037, T038, T040, T041 | `OptionLetterTest` (012.1, 012.4), `GameTest` (012.2, 012.3), `GameServiceTest` (012.1, 012.4), `GameApiIntegrationTest` (012.1–012.4, cuerpo inválido) | ✅ |
| RF-011 Retroalimentación | SPEC-013 | T018, T022, T026, T028 | `GameApiIntegrationTest` (013.1, 013.2) | ✅ |
| RF-008 Progreso | SPEC-014 | T022, T034, T036 | `GameTest` (014.3), `GameApiIntegrationTest` (014.1, 014.2, 014.3) | ✅ |
| RF-012 Resultado final | SPEC-015 | T035, T036 | `GameServiceTest` (015.1, 015.2, 015.3), `GameApiIntegrationTest` (015.1, 015.2, 015.3) | ✅ |
| RF-007 Nueva partida | SPEC-016 | T023, T030 | `GameServiceTest` (016.1, 016.2), `GameApiIntegrationTest` (016.1) | ✅ |
| RT-004 Estado independiente | SPEC-017 | T011, T020, T039 | `GameServiceTest` (017.1, 017.2, 017.3 concurrente, 50 partidas en paralelo) | ✅ |
| RT-006 Protección de respuestas | SPEC-018 | T019, T021, T038 | `AnswerProtectionIntegrationTest` (018.1, 018.2, 018.3), `GameApiIntegrationTest` (018.1 sala), `GameTest` (018.3), `ArchitectureTest` (DTOs sin clave) | ✅ |
| RF-008 Partida inexistente | SPEC-019 | T012, T038, T041 | `GameServiceTest` (019.1), `GameApiIntegrationTest` (019.1, 019.2) | ✅ |
| RF-009 Interacción mediante API | SPEC-001, 003, 011, 013–016 | T024, T036, T040, T048–T050 | `GameApiIntegrationTest` (contrato HTTP completo, Problem Details, documentación OpenAPI y ejemplos de error contra respuestas reales), `OpenApiContractTest` (`docs/openapi.json` al día) | ✅ |
| RF-010 Interfaz gráfica | — | — | Fuera de alcance (CLR-016) | N/A |
| RT-005 Testing | Todas | T015–T019, T025, T026, T029–T031, T034, T035, T037–T039, T042 | 122 pruebas | ✅ |

### Principios de la constitución verificados por pruebas

| Principio | Verificación automática | Resultado |
|---|---|---|
| II Protección de respuestas | `AnswerProtectionIntegrationTest`, `ArchitectureTest.queryDtosHaveNoKeyField` | ✅ |
| III Arquitectura MVC | `ArchitectureTest` (modelo sin Spring, servicio sin HTTP, excepciones sin HTTP, DTOs sin modelo, solo paquetes permitidos) | ✅ |
| IV Pruebas y cobertura | `jacoco:check` en la fase `verify` | ✅ |

## 4. Criterios de éxito

| Criterio | Evidencia | Resultado |
|---|---|---|
| SC-001 Partida perfecta en ≤ 17 interacciones | `GameApiIntegrationTest.perfectGame`: 1 inicio + 15 respuestas + 1 resultado = 17 | ✅ |
| SC-002 Clave ausente antes de responder | `AnswerProtectionIntegrationTest.noPendingKeyIsExposed`: 15 preguntas × 3 consultas | ✅ |
| SC-003 Orden y texto de las 15 preguntas | `QuestionBankTest.matchesAnnexA` contra una transcripción independiente del Anexo A | ✅ |
| SC-004 50 partidas simultáneas sin interferencia | `GameServiceTest.fiftyParallelGames`: 50 partidas en 16 hilos, todas `WON`, ids únicos | ✅ |
| SC-005 Respuesta < 1 s | Servicio: 850 operaciones, media 3,3 ms. HTTP contra la app levantada: media 15,0 ms, p95 63,1 ms, máximo 171,6 ms (sección 5) | ✅ |
| SC-006 Puesta en marcha con el README en < 10 min | `README.md`: requisito único JDK 17, un comando para compilar y otro para ejecutar; recorrido verificado en la sección 5 | ✅ |
| SC-007 Toda SPEC con verificación automatizada | Este documento, sección 3: 19 / 19 y 48 / 48 criterios | ✅ |

## 5. Evidencia manual: escenarios del quickstart (T045)

Aplicación levantada con `java -jar target/escape-the-specs-1.0.0.jar` y escenarios de
`quickstart.md` ejecutados por HTTP con PowerShell (`Invoke-WebRequest`) el 2026-12-15:

| Escenario | Observado | Resultado |
|---|---|---|
| Inicio (SPEC-001) | 201, sala 1, Q01, 3 intentos | OK |
| Error y reintento (SPEC-006) | A: correcta=False, intentos 2; B: correcta=True, intentos 2 | OK |
| Sala bloqueada (SPEC-011) | 409 ROOM_LOCKED | OK |
| Opción inválida (SPEC-012) | 400 INVALID_OPTION; intentos 2 | OK |
| Victoria (SPEC-009) | WON, 5 salas: ¡Correcto! ¡Escapaste del laboratorio! Completaste las 5 salas. | OK |
| Derrota (SPEC-008) | LOST, 0 salas: Respuesta incorrecta. La opción correcta era B. Te quedaste sin intentos. El laboratorio quedó bloqueado. | OK |
| Resultado (SPEC-015) | ganada WON, perdida LOST, en curso 409 GAME_NOT_FINISHED | OK |
| Swagger UI | 200 | OK |

Tiempos (SC-005): 30 solicitudes HTTP; media 15,0 ms; p95 63,1 ms; máximo 171,6 ms (la primera
incluye el calentamiento de la JVM).

**Hallazgo de la ejecución manual**: la primera corrida mostró los acentos mal decodificados en
Windows PowerShell 5.1, porque las respuestas declaraban `application/json` sin `charset`. Se
agregó la prueba `GameApiIntegrationTest.responsesDeclareUtf8` (falló, como se esperaba), se
corrigió con `Utf8ResponseAdvice` y la prueba pasó. La segunda corrida, registrada arriba, muestra
los mensajes correctos. Detalle en `analysis.md` §8 (D2).

## 6. Protección de la clave en los logs (constitución, principio II)

`GameService` registra en nivel INFO solo el identificador de la partida, el de la pregunta, el
estado y los intentos restantes; nunca la opción elegida ni la correcta, porque con ambas se podría
reconstruir la clave. Durante la ejecución de la sección 5 el log tuvo 48 líneas, 20 de ellas de
respuestas procesadas, con este formato:

```text
INFO ... GameService : Partida 97b13866-...: respuesta a Q01 procesada; estado IN_PROGRESS, intentos restantes 2
```

Búsqueda de `option`, `correct` y `opci` en el log completo: **0 coincidencias**.

## 7. Cobertura (JaCoCo)

| Paquete | Líneas | % | Ramas |
|---|---|---|---|
| `controller` | 72 / 72 | 100 % | 11 / 18 |
| `dto` | 10 / 10 | 100 % | — |
| `exception` | 24 / 26 | 92,3 % | 2 / 2 |
| `mapper` | 78 / 78 | 100 % | 25 / 25 |
| **`model`** | **119 / 126** | **94,4 %** | 59 / 71 |
| `repository` | 50 / 51 | 98,0 % | 17 / 22 |
| **`service`** | **25 / 25** | **100 %** | 5 / 6 |
| Clase de arranque | 1 / 3 | 33,3 % | — |
| **Total** | **379 / 391** | **96,9 %** | 119 / 144 (82,6 %) |

Reporte HTML: `target/site/jacoco/index.html` después de `./mvnw verify`.

## 8. Resultados por clase de prueba (Surefire)

| Clase | Pruebas | Fallos | Errores |
|---|---|---|---|
| `ArchitectureTest` | 6 | 0 | 0 |
| `AnswerProtectionIntegrationTest` | 3 | 0 | 0 |
| `GameApiIntegrationTest` | 44 | 0 | 0 |
| `OpenApiContractTest` | 1 | 0 | 0 |
| `GameTest` | 29 | 0 | 0 |
| `OptionLetterTest` | 14 | 0 | 0 |
| `QuestionBankTest` | 10 | 0 | 0 |
| `GameServiceTest` | 15 | 0 | 0 |
| **Total** | **122** | **0** | **0** |

## 9. Definición de terminado (constitución, sección 8)

| Condición | Estado |
|---|---|
| 1. Cada tarea implementa SPEC identificadas y no agrega comportamiento no especificado | ✅ Las adiciones de la implementación (D1–D4 de `analysis.md` §8) se incorporaron al plan, al modelo de datos y al contrato |
| 2. Respeta la separación de capas del principio III | ✅ `ArchitectureTest` |
| 3. Tiene pruebas automatizadas que referencian sus SPEC y pasan | ✅ 122 pruebas; 48 / 48 criterios en `@DisplayName` |
| 4. `./mvnw verify` sin fallos, con la regla de cobertura cumplida | ✅ |
| 5. Marcada en `docs/tasks.md` y con commit que referencia la tarea | ✅ 50 / 50; commits `feat(T005-T016)`, `feat(T017-T041)`, etc. |