# Investigación técnica (Fase 0): Escape the Specs

**Fecha**: 2026-12-15 | **Plan**: `plan.md`

Cada decisión sigue el formato *Decisión / Justificación / Alternativas consideradas*.

## R-01 — Framework y versión

- **Decisión**: Spring Boot 4.2.0 sobre Java 17, con `spring-boot-starter-webmvc` y
  `spring-boot-starter-validation`.
- **Justificación**: es la versión estable por defecto de start.spring.io a la fecha y soporta
  Java 17, que es el JDK instalado. Se verificó con un proyecto descartable (compilación, arranque,
  springdoc y JaCoCo).
- **Alternativas**: Spring Boot 3.5 (más antiguo, sin ventaja); Quarkus o Javalin (menos
  familiares para los evaluadores y sin beneficio funcional).

## R-02 — Almacenamiento del estado

- **Decisión**: `ConcurrentHashMap<UUID, Game>` detrás de la interfaz `GameRepository`.
- **Justificación**: RT-004 no exige persistencia; la interfaz permite cambiar de almacenamiento sin
  tocar el servicio.
- **Alternativas**: H2 en memoria (agrega JPA y complejidad sin requisito); sesión HTTP (ata el
  estado al cliente y complica las pruebas con Postman).

## R-03 — Concurrencia dentro de una partida

- **Decisión**: los métodos de `Game` que leen o modifican estado son `synchronized`.
- **Justificación**: garantiza la serialización exigida por CLR-013 con el mecanismo más simple;
  la contención es mínima porque cada partida tiene su propio monitor.
- **Alternativas**: `ReentrantLock` por partida (más código, mismo resultado);
  `ConcurrentHashMap.compute` (mezcla reglas de dominio con el repositorio).

## R-04 — Fuente del banco de preguntas

- **Decisión**: archivo `src/main/resources/question-bank.json` cargado una vez al iniciar por
  `QuestionBank`, que valida la estructura y falla el arranque si es inválida.
- **Justificación**: separa los datos del código (los textos se revisan contra el enunciado sin
  leer Java) y cumple la decisión técnica 4 de la constitución.
- **Alternativas**: constantes en una clase Java (mezcla datos y código); base de datos (fuera de
  alcance).

## R-05 — Representación de errores

- **Decisión**: Problem Details (RFC 9457) con `ProblemDetail` de Spring y una propiedad `code`.
- **Justificación**: es el estándar y lo soporta Spring de forma nativa; `code` permite a los
  clientes y a las pruebas distinguir errores con el mismo código HTTP (por ejemplo, los 409).
- **Alternativas**: un objeto de error propio (reinventa el estándar).

## R-06 — Código HTTP para sala bloqueada y partida terminada

- **Decisión**: 409 Conflict.
- **Justificación**: la operación es válida en forma pero entra en conflicto con el estado actual
  del recurso (constitución, decisión 6). 403 implicaría un problema de permisos del usuario, que no
  existe en este sistema.
- **Alternativas**: 403 Forbidden; 423 Locked (WebDAV, poco conocido por los clientes).

## R-07 — Identificadores de pregunta

- **Decisión**: `Q01` a `Q15`, en el orden del enunciado.
- **Justificación**: legibles al probar con Postman y estables; el número coincide con el del
  enunciado.
- **Alternativas**: UUID por pregunta (ilegible); `R1-Q1` (redundante con la sala).

## R-08 — Protección de la clave de respuestas

- **Decisión**: los DTOs de consulta no tienen campo para la clave; la clave solo viaja en
  `AnswerFeedbackResponse` y en `lastAnswer`, ambos posteriores a una respuesta procesada.
- **Justificación**: la protección queda garantizada por los tipos, no por un filtro que podría
  olvidarse (constitución, principio II).
- **Alternativas**: anotar el campo con `@JsonIgnore` en el modelo (frágil y acopla el modelo a
  JSON).

## R-09 — Documentación interactiva

- **Decisión**: springdoc-openapi 3.3.0 con Swagger UI en `/swagger-ui.html`.
- **Justificación**: el enunciado sugiere Swagger o Postman; springdoc genera la especificación
  OpenAPI desde los controladores sin mantener un archivo a mano.
- **Alternativas**: colección de Postman sola (no autodescriptiva); OpenAPI escrito a mano (se
  desincroniza).

## R-10 — Verificación de la arquitectura

- **Decisión**: una prueba JUnit que recorre las fuentes de `model` y `service` y falla si importan
  `org.springframework.web`, `jakarta.servlet` o (en `model`) cualquier paquete de Spring.
- **Justificación**: hace verificable el principio III sin agregar dependencias (principio VII).
- **Alternativas**: ArchUnit (dependencia adicional no prevista en la constitución).

## R-11 — Interpretación de la opción

- **Decisión**: `OptionLetter.parse` recorta espacios y pasa a mayúsculas; acepta solo `A`–`D`.
- **Justificación**: CLR-011; mantiene el rechazo de CLR-001 para cualquier otro valor.
