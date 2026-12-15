# Escape the Specs

[![CI](https://github.com/PabloKaz/escape-the-specs/actions/workflows/ci.yml/badge.svg)](https://github.com/PabloKaz/escape-the-specs/actions/workflows/ci.yml)

API REST de trivia en formato sala de escape, construida con **Spec-Driven Development** para el
challenge *Java Sharks · Escape the Specs*.

Despertás encerrado en un laboratorio de software. Para escapar hay que atravesar cinco salas y
responder tres preguntas sobre SDD en cada una. Cada sala da tres intentos; si se agotan, el
laboratorio queda bloqueado.

| Sala | Nombre | Temática |
|---|---|---|
| 1 | Constitution Room | Principios y restricciones |
| 2 | Specification Room | Requerimientos y especificaciones |
| 3 | Clarification Room | Ambigüedades y clarificaciones |
| 4 | Planning Room | Planificación y tareas |
| 5 | Validation Room | Consistencia, implementación y validación |

## Estado

| | |
|---|---|
| Pruebas | 122 automatizadas, 0 fallos |
| Especificaciones | 19 SPEC y 48 criterios de aceptación, todos verificados por pruebas |
| Cobertura de líneas | 94 % en `model`, 100 % en `service` (mínimo exigido: 80 %) |
| Evidencia | [`docs/validation.md`](docs/validation.md) |
| Integración continua | GitHub Actions ejecuta `./mvnw verify` con Java 17 en cada push y pull request |

## Requisitos

- **JDK 17** o superior en el `PATH` (`java -version`).
- Nada más: el proyecto incluye Maven Wrapper, que descarga Maven 3.10.2 la primera vez.

## Compilar y probar

```bash
./mvnw verify          # Linux, macOS o Git Bash
```

```powershell
.\mvnw.cmd verify      # Windows
```

`verify` compila, ejecuta las 122 pruebas, genera el reporte de cobertura en
`target/site/jacoco/index.html` y falla si la cobertura de `model` o `service` baja del 80 %.

## Ejecutar

```bash
./mvnw spring-boot:run
```

```powershell
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080/api/v1`. Para cambiar el puerto:
`./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=9090`.

## Jugar

### Con Swagger UI (lo más simple)

Abrir <http://localhost:8080/swagger-ui.html>, usar **POST /api/v1/games** para iniciar una partida,
copiar el `gameId` y responder con **POST /api/v1/games/{gameId}/answers**.

### Con PowerShell

```powershell
$api = 'http://localhost:8080/api/v1'

# Iniciar una partida y ver la primera pregunta
$start = Invoke-RestMethod -Method Post "$api/games"
$id = $start.game.gameId
$start.currentQuestion.statement
$start.currentQuestion.options | Format-Table

# Responder (la opción admite mayúsculas o minúsculas)
$body = @{ questionId = 'Q01'; option = 'B' } | ConvertTo-Json
$feedback = Invoke-RestMethod -Method Post "$api/games/$id/answers" -ContentType 'application/json' -Body $body
$feedback.message

# Siguiente pregunta, progreso, sala y resultado final
Invoke-RestMethod "$api/games/$id/current-question"
Invoke-RestMethod "$api/games/$id"
Invoke-RestMethod "$api/games/$id/rooms/1"
Invoke-RestMethod "$api/games/$id/result"     # disponible cuando la partida termina
```

En Windows PowerShell 5.1, una respuesta de error (por ejemplo `409` al consultar una sala
bloqueada) se muestra como excepción. Su cuerpo Problem Details queda en
`$_.ErrorDetails.Message` dentro de un `catch`; en PowerShell 7 se puede usar
`-SkipHttpErrorCheck`.

### Con curl

```bash
API=http://localhost:8080/api/v1

# Iniciar una partida (con jq, para extraer el id)
GAME=$(curl -s -X POST $API/games | jq -r .game.gameId)

curl -s $API/games/$GAME/current-question | jq
curl -s -X POST $API/games/$GAME/answers \
     -H 'Content-Type: application/json' \
     -d '{"questionId":"Q01","option":"B"}' | jq
curl -s $API/games/$GAME | jq
curl -s $API/games/$GAME/rooms/3 | jq        # 409 ROOM_LOCKED al inicio
```

## API

| Método y ruta | Propósito | Respuesta |
|---|---|---|
| `POST /api/v1/games` | Iniciar una partida (también para volver a jugar) | `201` + `Location` |
| `GET /api/v1/games/{gameId}` | Estado y progreso | `200` |
| `GET /api/v1/games/{gameId}/current-question` | Pregunta actual, sin la respuesta | `200`, `409` si terminó |
| `POST /api/v1/games/{gameId}/answers` | Responder `{questionId, option}` | `200` con retroalimentación |
| `GET /api/v1/games/{gameId}/rooms/{roomNumber}` | Estado de una sala | `200`, `409` si está bloqueada |
| `GET /api/v1/games/{gameId}/result` | Resultado final | `200`, `409` si sigue en curso |

Los errores siguen Problem Details (RFC 9457) con un campo `code` estable: `INVALID_GAME_ID`,
`VALIDATION_ERROR`, `INVALID_OPTION`, `GAME_NOT_FOUND`, `ROOM_NOT_FOUND`, `GAME_FINISHED`,
`QUESTION_NOT_CURRENT`, `ROOM_LOCKED` y `GAME_NOT_FINISHED`. Contrato completo con ejemplos:
[`specs/001-escape-room-trivia-api/contracts/rest-api.md`](specs/001-escape-room-trivia-api/contracts/rest-api.md).
Especificación OpenAPI generada: `/v3/api-docs`, y una copia exportada en
[`docs/openapi.json`](docs/openapi.json) para revisar el contrato sin levantar la API (se puede
importar en Postman o Insomnia). Swagger UI documenta cada campo de las respuestas y muestra un
ejemplo real de cada código de error.

Si cambia la API, `docs/openapi.json` se regenera con `./mvnw verify -Dopenapi.export=true`;
`OpenApiContractTest` falla mientras el archivo esté desactualizado.

### Reglas principales

- Cada partida empieza en la sala 1, pregunta 1, con 3 intentos.
- Los 3 intentos se comparten entre las tres preguntas de la sala. Un error descuenta un intento y
  se reintenta la misma pregunta; un acierto no descuenta ni repone intentos.
- Completar una sala desbloquea la siguiente y repone los intentos a 3.
- Acertar la pregunta 15 gana la partida (`WON`); quedarse sin intentos la pierde (`LOST`).
- La respuesta correcta nunca se envía antes de responder: solo aparece en la retroalimentación de
  la pregunta ya respondida.
- Una opción inválida (por ejemplo `"E"`) o una pregunta que no es la actual se rechazan sin
  consumir intentos.

## Arquitectura

Separación MVC con dependencias en una sola dirección, verificada por `ArchitectureTest`:

```text
src/main/java/com/javasharks/escapethespecs/
├── controller/   GameController (endpoints), ApiExceptionHandler (Problem Details), Utf8ResponseAdvice
├── service/      GameService: casos de uso
├── model/        Game (agregado con todas las reglas), Room, Question, Option, OptionLetter,
│                 GameStatus, RoomStatus, AnswerOutcome, GameSnapshot, RoomAccess
├── dto/          records de entrada y salida; ninguno de consulta tiene la clave de respuesta
├── mapper/       GameMapper: modelo → DTO y mensajes en español
├── repository/   QuestionBank (carga question-bank.json), InMemoryGameRepository
└── exception/    excepciones de dominio sin dependencias HTTP
```

- **Model** no depende de Spring: las reglas del juego se prueban sin levantar la aplicación.
- **Estado en memoria** (`ConcurrentHashMap`); las partidas se pierden al reiniciar.
- **Concurrencia**: los métodos de `Game` están sincronizados; respuestas simultáneas a una misma
  partida equivalen a procesarlas de a una (SPEC-017.3).
- **Banco de preguntas**: `src/main/resources/question-bank.json`, transcrito del enunciado y
  validado al arrancar.

## Stack

Java 17 · Spring Boot 4.2.0 (Spring Framework 7.1, Tomcat 11) · Jackson 3 · Hibernate Validator 9 ·
springdoc-openapi 3.3.0 · JUnit Jupiter 6 · AssertJ · JaCoCo 0.8.16 · Maven 3.10.2.
Versiones y justificación: [`docs/constitution.md`](docs/constitution.md), sección 4.

## Spec-Driven Development

El proyecto se construyó con [GitHub Spec Kit](https://github.com/github/spec-kit) 1.5.2, siguiendo
las fases del enunciado. Cada fase produjo un artefacto y un commit propio.

| Fase | Comando de Spec Kit | Entregable |
|---|---|---|
| 1. Constitution | `/speckit-constitution` | [`docs/constitution.md`](docs/constitution.md): principios, stack con versiones y quality gates |
| 2. Specification | `/speckit-specify` | [`docs/spec.md`](docs/spec.md): 19 SPEC con 48 criterios Dado/Cuando/Entonces |
| 3. Clarification | `/speckit-clarify` | [`docs/clarifications.md`](docs/clarifications.md): 18 decisiones (CLR-001 a CLR-018) |
| 4. Technical Plan | `/speckit-plan` | [`docs/plan.md`](docs/plan.md): organización MVC, contrato y estrategia de pruebas |
| 5. Tasks | `/speckit-tasks` | [`docs/tasks.md`](docs/tasks.md): 50 tareas por historia de usuario |
| 6. Analysis | `/speckit-analyze` | [`docs/analysis.md`](docs/analysis.md): 9 hallazgos corregidos antes de implementar, y convergencia posterior |
| 7. Implementation | `/speckit-implement` | `src/`: código y pruebas |
| 8. Validation | — | [`docs/validation.md`](docs/validation.md): matriz RF → SPEC → tarea → prueba → resultado |

**Trazabilidad**: los requerimientos del enunciado (`RF-xxx`, `RT-xxx`) se especifican en `SPEC-xxx`,
las dudas se resuelven en `CLR-xxx`, las tareas (`Txxx`) citan sus SPEC, cada prueba nombra en su
`@DisplayName` el criterio que verifica y cada commit referencia sus tareas.

`docs/` contiene los entregables. `specs/001-escape-room-trivia-api/` es el espacio de trabajo de
Spec Kit, con los mismos artefactos y además `research.md`, `data-model.md`, `quickstart.md`,
`contracts/` y `checklists/`.

## Fuera de alcance

La interfaz gráfica opcional (RF-010) no forma parte de esta entrega (CLR-016). Si se construye,
será una feature posterior con su propia especificación que solo consumirá esta API.
