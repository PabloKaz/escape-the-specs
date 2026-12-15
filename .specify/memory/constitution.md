# Escape the Specs — Constitution

| Campo | Valor |
|---|---|
| Proyecto | Escape the Specs — Java Sharks, Spec-Driven Development Challenge |
| Documento | Constitution (principios, restricciones y stack tecnológico) |
| Versión | 1.1.1 |
| Estado | Ratificada |
| Fecha de ratificación | 2026-12-15 |
| Última enmienda | 2026-12-15 |
| Modalidad | Individual |
| Requerimiento fuente | Enunciado *Java Sharks · Escape the Specs* (RF-001 a RF-012, RT-001 a RT-006 y requisitos SDD y de arquitectura actualizados) |

## 1. Propósito y alcance

Esta constitución es el documento rector del proyecto. Establece los principios no negociables,
el stack tecnológico, las convenciones y las reglas de trabajo que gobiernan todos los demás
artefactos: especificación, clarificaciones, plan, tareas, código, pruebas y evidencias. Ante un
conflicto entre un artefacto y esta constitución, prevalece la constitución, salvo que se enmiende
según la sección 9.

**Dentro del alcance**

- API REST en Java que implementa el juego de trivia en formato sala de escape: 5 salas,
  15 preguntas de opción múltiple, intentos por sala, desbloqueo secuencial, victoria y derrota.
- Documentación SDD completa en `docs/` y pruebas automatizadas.
- Interfaz gráfica opcional que consume la API (ver principio VII).

**Fuera del alcance**

- Base de datos y persistencia tras reiniciar la aplicación.
- Autenticación, usuarios, rankings o puntajes acumulados.
- Despliegue en un servidor público.
- Edición del banco de preguntas en tiempo de ejecución.

## 2. Glosario

| Término | Definición |
|---|---|
| Partida (*game*) | Sesión de juego independiente, identificada por un UUID, con su propio estado. |
| Sala (*room*) | Una de las cinco etapas del juego; contiene tres preguntas en orden fijo. |
| Pregunta (*question*) | Enunciado con cuatro opciones (A–D) y exactamente una opción correcta. |
| Intentos (*attempts*) | Contador de errores permitidos en la sala actual; comienza en 3 en cada sala. |
| Estado de partida | `IN_PROGRESS`, `WON` o `LOST`. |
| Clave de respuesta | Opción correcta de una pregunta; información reservada al backend. |
| Retroalimentación | Respuesta de la API a una respuesta del jugador: acierto, opción correcta, intentos restantes y estado. |
| Jugador | Persona que usa el juego; no conoce la clave antes de responder. |
| Developer | Responsable del desarrollo; conoce la clave y aplica SDD. |

## 3. Principios fundamentales

Cada principio indica su origen en el enunciado y cómo se verifica su cumplimiento.

### I. Especificación primero (Spec-First)

- Ningún código de producción se escribe sin una especificación aprobada (`SPEC-xxx` en
  `docs/spec.md`) que lo justifique.
- Todo comportamiento implementado MUST corresponder a una SPEC. Todo comportamiento no
  especificado, incluido el generado por asistentes de IA, MUST eliminarse o incorporarse
  mediante un cambio de especificación aprobado.
- Las especificaciones describen el **QUÉ** (comportamiento observable y criterios de
  aceptación); el **CÓMO** pertenece exclusivamente a `docs/plan.md`.

*Origen*: sección 9 del enunciado. *Verificación*: `docs/analysis.md` (cobertura SPEC ↔ tareas)
y matriz de trazabilidad de `docs/validation.md`.

### II. Backend autoritativo y protección de respuestas (NO NEGOCIABLE)

- Toda regla de juego (validación de respuestas, intentos, desbloqueo de salas, victoria y
  derrota) MUST ejecutarse en el backend. El cliente solo envía la opción elegida.
- La clave de respuesta MUST NOT aparecer en ninguna respuesta de la API (pregunta actual,
  progreso, estado o resultado) antes de que el jugador responda esa pregunta. Solo se comunica
  en la retroalimentación de una respuesta ya procesada.
- La validación MUST NOT depender de datos provistos por el cliente distintos del identificador
  de la partida y la opción elegida.
- Los DTOs de salida que exponen preguntas MUST ser tipos distintos del modelo interno que
  contiene la clave, de modo que la fuga sea imposible por construcción.
- La clave de respuesta MUST NOT registrarse en logs.

*Origen*: RF-003, RF-004.3, RT-006. *Verificación*: pruebas de integración que inspeccionan el
JSON completo de cada endpoint de consulta y confirman la ausencia de la clave.

### III. Arquitectura MVC por capas

- El código MUST organizarse en capas identificables por paquete y por nombre de clase:
  - **Controller** (`*Controller`): expone los endpoints REST, valida el formato de la entrada,
    delega en el Service y traduce el resultado a HTTP. MUST NOT contener reglas de juego.
  - **Service** (`*Service`): concentra la lógica de negocio y coordina las operaciones.
    MUST NOT depender de tipos HTTP ni de Spring MVC.
  - **Model**: dominio y estado (partida, sala, pregunta, opción, intentos, estado de partida).
    MUST NOT conocer HTTP, JSON ni la capa de presentación.
  - Componentes auxiliares permitidos: **DTO** (contratos de entrada y salida), **Mapper**
    (Model → DTO), **Repository** (almacenamiento en memoria) y manejador global de errores.
- Las dependencias fluyen en un solo sentido: Controller → Service → Model / Repository.

*Origen*: requisito obligatorio de arquitectura MVC. *Verificación*: revisión de estructura de
paquetes en `docs/analysis.md` y `docs/validation.md`; ningún import de `org.springframework.web`
en `service` ni en `model`.

### IV. Pruebas automatizadas obligatorias

- Cada SPEC MUST tener al menos una prueba automatizada que verifique sus criterios de
  aceptación, y cada prueba MUST indicar la SPEC que verifica en su `@DisplayName`.
- Niveles mínimos: pruebas unitarias de Service y Model (reglas de juego) y pruebas de
  integración HTTP con MockMvc (contrato de la API y protección de respuestas).
- Los escenarios de RT-005 MUST estar cubiertos en su totalidad.
- La cobertura de líneas MUST ser ≥ 80 % en los paquetes `service` y `model`; la regla se aplica
  con `jacoco:check` y hace fallar el build si no se cumple.
- `./mvnw verify` MUST terminar sin fallos antes de dar por completada cualquier tarea.

*Origen*: RT-005 y criterio de evaluación "Testing y validación". *Verificación*: reportes de
Surefire y JaCoCo citados en `docs/validation.md`.

### V. Trazabilidad de punta a punta

- Identificadores estables y únicos: `RF-xxx` / `RT-xxx` (enunciado), `SPEC-xxx`
  (especificaciones), `CLR-xxx` (clarificaciones), `Txxx` (tareas, formato de Spec Kit: `T001`).
- Cada SPEC referencia los RF/RT que cubre; cada tarea, las SPEC que implementa; cada prueba,
  la SPEC que verifica; cada commit, la tarea o fase correspondiente.
- `docs/validation.md` MUST contener una matriz RF → SPEC → Tarea → Prueba → Resultado.

*Origen*: objetivo de aprendizaje 10 y criterio "Trazabilidad y documentación". *Verificación*:
matriz completa, sin RF ni SPEC huérfanos.

### VI. Clarificar antes de implementar

- Toda ambigüedad, contradicción u omisión del enunciado MUST registrarse en
  `docs/clarifications.md` con: pregunta, opciones consideradas, decisión, justificación y
  artefactos impactados.
- Ninguna decisión de negocio se toma implícitamente en el código: si no está en la spec o en
  una clarificación, no se implementa.
- Las decisiones comunicadas centralmente por los organizadores prevalecen sobre las propias y
  se registran citando su origen.

*Origen*: sección 9 (Clarification) y condición general 16. *Verificación*: cada CLR está
reflejada en la spec y no queda ninguna ambigüedad de impacto alto abierta antes del plan.

### VII. Simplicidad y alcance acotado (YAGNI)

- Estado en memoria, sin base de datos, sin autenticación y sin persistencia tras reiniciar.
- No se agregan funcionalidades no solicitadas, salvo que estén especificadas y justificadas en
  `docs/spec.md`.
- Toda dependencia nueva requiere una enmienda PATCH de esta constitución.
- La interfaz gráfica es opcional y secundaria: se construye solo después de completar y validar
  la API, MUST consumir exclusivamente la API REST pública y MUST NOT agregar, replicar ni
  alterar reglas de juego.

*Origen*: RT-002, RT-004, RF-010 y sección 12. *Verificación*: `docs/analysis.md` no reporta
tareas sin SPEC asociada.

### VIII. Uso responsable de asistentes de IA

- El código y los documentos generados con IA MUST revisarse contra esta constitución y la spec
  antes de aceptarse.
- Si una propuesta de IA contradice un principio, se corrige la propuesta o se gestiona una
  enmienda justificada; nunca se ignora el principio.
- El flujo SDD se ejecuta con GitHub Spec Kit sobre Claude Code; los artefactos generados se
  revisan y ajustan antes de aprobarse.

*Origen*: condición general 7. *Verificación*: commits por fase y revisión registrada en
`docs/analysis.md`.

## 4. Stack tecnológico

Versiones verificadas el 2026-12-15 mediante un proyecto de prueba descartable: compilación,
arranque del contexto, `/v3/api-docs`, Swagger UI y reporte de JaCoCo con `./mvnw verify`.

| Componente | Tecnología | Versión |
|---|---|---|
| Lenguaje | Java (JDK) | 17 LTS (`java.version=17`) |
| Framework backend | Spring Boot (`spring-boot-starter-parent`) | 4.2.0 |
| Web | Spring Web MVC (`spring-boot-starter-webmvc`) | Spring Framework 7.1.0 |
| Servidor embebido | Apache Tomcat | 11.0.27 |
| JSON | Jackson | 3.1.8 |
| Validación de entrada | Jakarta Bean Validation / Hibernate Validator (`spring-boot-starter-validation`) | 9.1.6.Final |
| Build | Apache Maven mediante Maven Wrapper (`mvnw`, wrapper 3.3.4) | 3.10.2 |
| Documentación y prueba de la API | springdoc-openapi (`springdoc-openapi-starter-webmvc-ui`), Swagger UI | 3.3.0 / 5.36.0 |
| Pruebas | JUnit Jupiter | 6.1.3 |
| Pruebas | Spring Boot Test + MockMvc (`spring-boot-starter-webmvc-test`, `spring-boot-starter-validation-test`) | 4.2.0 |
| Aserciones y dobles de prueba | AssertJ / Mockito | 3.27.7 / 5.24.0 |
| Cobertura | JaCoCo Maven Plugin | 0.8.16 |
| Frontend (opcional) | HTML, CSS y JavaScript (módulos ES) con Three.js, servido como recurso estático por Spring Boot | Three.js 0.187.0 |
| Herramienta SDD | GitHub Spec Kit (`specify-cli`) con integración Claude Code | 1.5.2.dev0 |
| Control de versiones | Git y GitHub | — |

Las versiones gestionadas por Spring Boot no se sobrescriben en el `pom.xml`. Cualquier cambio de
versión del stack requiere una enmienda PATCH de esta constitución.

## 5. Decisiones y restricciones técnicas

1. **Estado en memoria**: las partidas se guardan en un repositorio en memoria
   (`ConcurrentHashMap<UUID, Game>`) y se pierden al reiniciar (permitido por RT-004).
2. **Aislamiento y concurrencia**: cada partida tiene estado propio; las operaciones que
   modifican una misma partida MUST ser atómicas respecto de esa partida.
3. **Identificadores**: las partidas se identifican con UUID generados por el servidor.
4. **Banco de preguntas**: las 15 preguntas, sus opciones y claves se cargan al iniciar desde un
   recurso del backend, son inmutables y su texto MUST coincidir literalmente con el enunciado.
5. **Opciones**: se identifican con las letras `A`, `B`, `C` y `D`.
6. **Errores**: Problem Details (RFC 9457) con códigos HTTP coherentes: 400 entrada inválida,
   404 partida inexistente, 409 operación no permitida por el estado del juego.
7. **Sin dependencias externas en ejecución**: no se requieren base de datos, red ni servicios
   adicionales; la aplicación arranca con `./mvnw spring-boot:run`.
8. **Codificación**: UTF-8 en código fuente, recursos y respuestas HTTP.

## 6. Convenciones

**Código**

- Paquete base `com.javasharks.escapethespecs`, con subpaquetes `controller`, `service`,
  `model`, `dto`, `mapper`, `repository` y `exception`.
- Identificadores en inglés; documentación SDD y mensajes dirigidos al jugador en español.
- DTOs como `record` de Java e inmutables; el modelo expone comportamiento, no setters públicos.
- Sin Lombok ni generadores de código: el código debe leerse tal como se ejecuta.
- Inyección de dependencias por constructor.

**API REST**

- Prefijo versionado `/api/v1`, recursos en plural y en minúsculas, JSON en `camelCase`.
- `POST` para acciones que cambian estado y `GET` para consultas, sin efectos secundarios.
- Cada endpoint documentado con OpenAPI (resumen, respuestas y códigos de error).

**Pruebas**

- Clases `*Test` (unitarias) y `*IntegrationTest` (integración HTTP); ambas se ejecutan en
  `./mvnw verify` mediante Surefire.
- Estructura *Given / When / Then* y `@DisplayName` con el formato `SPEC-xxx: descripción`.

**Git**

- Rama por fase SDD o funcionalidad; mensajes en formato Conventional Commits con referencia al
  ID (por ejemplo `feat(T012): validar respuesta incorrecta [SPEC-006]`).

## 7. Flujo de trabajo SDD

| Fase | Comando de Spec Kit | Artefacto entregable |
|---|---|---|
| Constitution | `/speckit-constitution` | `docs/constitution.md` |
| Specification | `/speckit-specify` | `docs/spec.md` |
| Clarification | `/speckit-clarify` | `docs/clarifications.md` |
| Planning | `/speckit-plan` | `docs/plan.md` |
| Tasks | `/speckit-tasks` | `docs/tasks.md` |
| Analysis | `/speckit-analyze` | `docs/analysis.md` |
| Implementation | `/speckit-implement` | código fuente y pruebas |
| Validation | ejecución de pruebas y reportes | `docs/validation.md` |

- Los siete documentos SDD viven en `docs/` con los nombres exigidos; `README.md` en la raíz.
- Los archivos de trabajo de Spec Kit (`.specify/`, `specs/`) son fuente de generación y MUST
  sincronizarse con `docs/` al cerrar cada fase. Ante una diferencia, `docs/` es la versión
  entregable.

**Quality gates**

1. No se planifica con ambigüedades de impacto alto abiertas.
2. No se implementa mientras `docs/analysis.md` reporte hallazgos de severidad CRÍTICA.
3. La entrega está lista solo cuando `docs/validation.md` muestra todas las SPEC verificadas.

## 8. Definición de terminado (Definition of Done)

Una tarea se considera terminada cuando:

1. Implementa una o más SPEC identificadas y no agrega comportamiento no especificado.
2. Respeta la separación de capas del principio III.
3. Tiene pruebas automatizadas que referencian sus SPEC y pasan.
4. `./mvnw verify` termina sin fallos, con la regla de cobertura cumplida.
5. Está marcada en `docs/tasks.md` y su commit referencia el ID de la tarea.

## 9. Gobernanza

- Esta constitución prevalece sobre cualquier otra práctica, preferencia o sugerencia de
  herramientas, incluidos los asistentes de IA.
- **Enmiendas**: se proponen por escrito con motivo e impacto en los artefactos, y actualizan la
  versión según versionado semántico: MAJOR (se elimina o redefine un principio), MINOR (se
  agrega un principio o sección, o se amplía de forma material), PATCH (aclaraciones,
  redacción o versiones del stack).
- **Cumplimiento**: `docs/analysis.md` verifica la consistencia de spec, plan y tareas con esta
  constitución antes de implementar; `docs/validation.md` verifica el cumplimiento final.

### Historial de versiones

| Versión | Fecha | Cambios |
|---|---|---|
| 1.0.0 | 2026-12-15 | Ratificación inicial: principios I–VIII, stack, quality gates y gobernanza. |
| 1.1.0 | 2026-12-15 | Se agregan ficha del documento, alcance, glosario, origen y verificación por principio, convenciones, Definition of Done e historial. Stack verificado con proyecto de prueba; Maven corregido de 3.9.16 a 3.10.2 (versión real del wrapper) y artefactos de Spring Boot 4 explicitados. |
| 1.1.1 | 2026-12-15 | PATCH por el hallazgo C1 de `docs/analysis.md`: los identificadores de tarea adoptan el formato `Txxx` que genera y procesa Spec Kit (antes `T-xxx`). |

**Version**: 1.1.1 | **Ratified**: 2026-12-15 | **Last Amended**: 2026-12-15
