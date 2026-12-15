# Quickstart: verificar Escape the Specs

**Requisitos**: JDK 17 o superior. No hace falta instalar Maven (se usa el wrapper incluido).

## 1. Compilar y ejecutar todas las pruebas

```bash
./mvnw verify          # Linux / macOS / Git Bash
mvnw.cmd verify        # Windows (cmd o PowerShell)
```

Resultado esperado: `BUILD SUCCESS`, todas las pruebas en verde y la regla de cobertura cumplida.
Reportes: `target/surefire-reports/` y `target/site/jacoco/index.html`.

## 2. Levantar la API

```bash
./mvnw spring-boot:run
```

Swagger UI: <http://localhost:8080/swagger-ui.html>

## 3. Jugar una partida desde la terminal (curl)

```bash
# Iniciar partida y guardar el identificador (requiere jq)
GAME=$(curl -s -X POST localhost:8080/api/v1/games | jq -r .game.gameId)

# Ver la pregunta actual
curl -s localhost:8080/api/v1/games/$GAME/current-question

# Responder (incorrecta a propósito: la correcta de Q01 es B)
curl -s -X POST localhost:8080/api/v1/games/$GAME/answers \
     -H 'Content-Type: application/json' -d '{"questionId":"Q01","option":"A"}'

# Consultar progreso, una sala bloqueada y el resultado (409 mientras esté en curso)
curl -s localhost:8080/api/v1/games/$GAME
curl -s localhost:8080/api/v1/games/$GAME/rooms/3
curl -s localhost:8080/api/v1/games/$GAME/result
```

## 4. Escenarios de validación manual

| Escenario | Pasos | Resultado esperado | SPEC |
|---|---|---|---|
| Inicio | `POST /games` | 201, sala 1, Q01, 3 intentos | 001 |
| Error y reintento | Responder A y luego B en Q01 | 2 intentos; luego acierto con 2 intentos | 006 |
| Sala bloqueada | `GET /rooms/3` al inicio | 409 `ROOM_LOCKED` | 011 |
| Opción inválida | Responder `"E"` | 400 `INVALID_OPTION`, intentos sin cambio | 012 |
| Victoria | Responder las 15 correctas (B C D A C B B C D B C A C B D) | `WON`, 5 salas | 009 |
| Derrota | Responder 3 veces A en Q01 | `LOST`, 0 salas | 008 |
| Resultado | `GET /result` al terminar | `WON`/`LOST` y salas completadas | 015 |
