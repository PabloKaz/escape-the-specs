# Escape the Specs — Constitution

Documento rector del proyecto **Escape the Specs** (Java Sharks, Spec-Driven Development
Challenge). Define los principios no negociables, el stack tecnológico y las reglas de trabajo.
Todo artefacto (spec, plan, tasks, código, tests) debe cumplirla. Ante un conflicto, prevalece
esta constitución salvo que se enmiende según la sección *Governance*.

## Core Principles

### I. Especificación primero (Spec-First)

- Ninguna línea de código de producción se escribe sin una especificación aprobada
  (`SPEC-xxx` en `docs/spec.md`) que la justifique.
- Todo comportamiento implementado MUST corresponder a una SPEC; todo comportamiento no
  especificado (incluido el generado por asistentes de IA) MUST eliminarse o incorporarse
  mediante un cambio de especificación aprobado antes de mergearse.
- Las especificaciones describen el **QUÉ** (comportamiento observable y criterios de
  aceptación); el **CÓMO** pertenece exclusivamente a `docs/plan.md`.

*Racional*: el desafío evalúa la aplicación de SDD; el código es consecuencia de la
especificación, no al revés.

### II. Backend autoritativo y protección de respuestas (NO NEGOCIABLE)

- Toda regla de juego (validación de respuestas, intentos, desbloqueo de salas, victoria y
  derrota) MUST ejecutarse en el backend. El cliente solo envía la opción elegida.
- La opción correcta MUST NOT aparecer en ninguna respuesta de la API (pregunta actual,
  progreso, estado, resultado) antes de que el jugador responda esa pregunta. Solo se
  comunica en la retroalimentación de una respuesta ya procesada.
- La validación MUST NOT depender de ningún dato provisto por el cliente distinto de la opción
  elegida y el identificador de la partida.
- Los DTOs de salida que exponen preguntas MUST ser tipos distintos del modelo interno que
  contiene la clave de respuesta, de modo que la fuga sea imposible por construcción.

*Racional*: requisitos RF-004.3 y RT-006; un error aquí invalida el juego.

### III. Arquitectura MVC por capas

- El código MUST organizarse en capas identificables por paquete y por nombre:
  - **Controller**: expone los endpoints REST, valida el formato de la entrada, delega en el
    Service y traduce resultados a HTTP. MUST NOT contener reglas de juego.
  - **Service**: concentra la lógica de negocio y coordina operaciones. MUST NOT depender de
    tipos HTTP ni de Spring MVC.
  - **Model**: dominio y estado (partida, sala, pregunta, opción, intentos, estado de partida).
    MUST NOT conocer HTTP, JSON ni la capa de presentación.
  - Componentes auxiliares permitidos: **DTO** (contratos de entrada/salida), **Mapper**
    (Model → DTO), **Repository** (almacenamiento en memoria), manejador global de errores.
- Las dependencias fluyen en un solo sentido: Controller → Service → Model/Repository.

*Racional*: requisito obligatorio de arquitectura y condición para la testabilidad.

### IV. Pruebas automatizadas obligatorias

- Cada SPEC MUST tener al menos una prueba automatizada que verifique sus criterios de
  aceptación; cada prueba MUST indicar la SPEC que verifica (`@DisplayName` con el ID).
- Niveles mínimos: pruebas unitarias del Service/Model (reglas de juego) y pruebas de
  integración HTTP con MockMvc (contrato de la API y protección de respuestas).
- Los escenarios de RT-005 MUST estar cubiertos en su totalidad.
- `./mvnw verify` MUST terminar sin fallos antes de dar por completada cualquier tarea.
- Cobertura de líneas MUST ser ≥ 80 % en los paquetes `service` y `model` (medida con JaCoCo).

*Racional*: "Testing y validación" es criterio de evaluación y la evidencia de `validation.md`
sale de estas pruebas.

### V. Trazabilidad de punta a punta

- Identificadores estables y únicos: requerimientos `RF-xxx`/`RT-xxx` (del enunciado),
  especificaciones `SPEC-xxx`, clarificaciones `CLR-xxx`, tareas `T-xxx`.
- Cada SPEC referencia los RF/RT que cubre; cada tarea referencia las SPEC que implementa;
  cada prueba referencia la SPEC que verifica.
- `docs/validation.md` MUST contener una matriz RF → SPEC → Tarea → Prueba → Resultado.

*Racional*: la trazabilidad es criterio de evaluación explícito y permite detectar huecos.

### VI. Clarificar antes de implementar

- Toda ambigüedad, contradicción u omisión detectada en el enunciado MUST registrarse en
  `docs/clarifications.md` con: pregunta, opciones consideradas, decisión y justificación.
- Ninguna decisión de negocio se toma implícitamente en el código: si no está en la spec o en
  una clarificación, no se implementa.
- Las decisiones comunicadas centralmente por los organizadores prevalecen sobre las propias y
  se registran citando su origen.

*Racional*: reducir el riesgo de implementar comportamientos basados en suposiciones.

### VII. Simplicidad y alcance acotado (YAGNI)

- Estado en memoria, sin base de datos, sin autenticación, sin persistencia tras reinicio
  (permitido explícitamente por RT-004).
- No se agregan funcionalidades no solicitadas por el enunciado salvo que estén especificadas
  y justificadas en `docs/spec.md`.
- La interfaz gráfica es opcional y secundaria: solo se construye después de completar la API
  y su validación, MUST consumir exclusivamente la API REST pública y MUST NOT agregar,
  replicar ni alterar reglas de juego.

*Racional*: el puntaje premia la calidad de los artefactos SDD, no el alcance extra.

### VIII. Uso responsable de asistentes de IA

- El código y los documentos generados con IA MUST revisarse contra esta constitución y
  contra la spec antes de aceptarse.
- Si una propuesta de IA contradice un principio, se corrige la propuesta o se gestiona una
  enmienda justificada; nunca se ignora el principio.
- El flujo SDD se ejecuta con GitHub Spec Kit sobre Claude Code; los artefactos generados se
  revisan y ajustan manualmente antes de aprobarse.

*Racional*: SDD con IA solo funciona si la especificación gobierna a la herramienta.

## Stack tecnológico y restricciones técnicas

### Stack

| Componente | Tecnología | Versión |
|---|---|---|
| Lenguaje | Java (JDK) | 17 (LTS) — compilación con `--release 17` |
| Framework backend | Spring Boot | 4.2.0 |
| Framework web | Spring Framework / Spring Web MVC | 7.1.0 (gestionado por Spring Boot) |
| Servidor embebido | Apache Tomcat | 11.0.27 (gestionado por Spring Boot) |
| Serialización JSON | Jackson | 3.1.8 (gestionado por Spring Boot) |
| Validación de entrada | Jakarta Bean Validation / Hibernate Validator | 9.1.6.Final (gestionado por Spring Boot) |
| Build | Apache Maven mediante Maven Wrapper (`mvnw`) | 3.9.16 |
| Documentación y prueba de la API | springdoc-openapi (OpenAPI 3 + Swagger UI) | 3.3.0 |
| Testing | JUnit Jupiter | 6.1.3 (gestionado por Spring Boot) |
| Testing | Spring Boot Test + MockMvc | 4.2.0 / 7.1.0 |
| Aserciones / mocks | AssertJ / Mockito | 3.27.7 / 5.24.0 |
| Ejecución de pruebas | Maven Surefire | 3.6.1 |
| Cobertura | JaCoCo Maven Plugin | 0.8.16 |
| Frontend (opcional) | HTML + CSS + JavaScript (ES modules) + Three.js, servido como recurso estático por Spring Boot | Three.js 0.187.0 |
| Herramienta SDD | GitHub Spec Kit (`specify-cli`) + Claude Code | Spec Kit 1.5.x |
| Control de versiones | Git + GitHub | — |

Las versiones gestionadas por Spring Boot no se sobrescriben manualmente en el `pom.xml`.
Cualquier cambio de versión del stack requiere una enmienda PATCH de esta constitución.

### Decisiones y restricciones técnicas

1. **Estado en memoria**: las partidas se guardan en un repositorio en memoria
   (`ConcurrentHashMap<UUID, Game>`). Se pierden al reiniciar la aplicación (permitido por RT-004).
2. **Aislamiento y concurrencia**: cada partida tiene estado propio; las operaciones que
   modifican una misma partida MUST ser atómicas respecto de esa partida.
3. **Identificadores**: las partidas se identifican con UUID generados por el servidor.
4. **Banco de preguntas**: las 15 preguntas, sus opciones y respuestas correctas se cargan al
   iniciar desde un recurso del backend, son inmutables y su contenido MUST coincidir
   literalmente con el enunciado.
5. **Formato de opciones**: las opciones se identifican con las letras `A`, `B`, `C`, `D`.
6. **Errores**: los errores de la API se devuelven en formato Problem Details (RFC 9457) con
   códigos HTTP coherentes (400 entrada inválida, 404 partida inexistente, 409 operación no
   permitida por el estado del juego).
7. **Idioma**: identificadores de código en inglés; documentación SDD y mensajes de la API
   dirigidos al jugador en español.
8. **Sin dependencias externas en ejecución**: no se requiere base de datos, red ni servicios
   adicionales; la aplicación arranca con `./mvnw spring-boot:run`.
9. **Sin despliegue**: no se exige servidor público; la ejecución local siguiendo el README es
   suficiente.

## Flujo de trabajo SDD y quality gates

1. **Orden de fases**: Constitution → Specification → Clarification → Planning → Tasks →
   Analysis → Implementation → Validation. Cada fase produce su artefacto en `docs/`.
2. **Artefactos oficiales**: los siete documentos SDD viven en `docs/` con los nombres exigidos
   por el enunciado (`constitution.md`, `spec.md`, `clarifications.md`, `plan.md`, `tasks.md`,
   `analysis.md`, `validation.md`); `README.md` en la raíz. Los archivos de trabajo de Spec Kit
   (`.specify/`, `specs/`) son fuente de generación y MUST sincronizarse con `docs/` al cerrar
   cada fase; ante una diferencia, `docs/` es la versión entregable.
3. **Gates**:
   - No se planifica con ambigüedades abiertas de impacto alto en la spec.
   - No se implementa mientras `docs/analysis.md` reporte hallazgos de severidad CRÍTICA.
   - Una tarea se marca completada solo si `./mvnw verify` pasa y sus pruebas existen.
   - La entrega se considera lista solo cuando `docs/validation.md` muestra todas las SPEC
     verificadas.
4. **Commits**: un commit por fase o tarea, con mensaje que referencie el ID correspondiente
   (por ejemplo `feat(T-012): validar respuesta incorrecta [SPEC-006]`).

## Governance

- Esta constitución prevalece sobre cualquier otra práctica, preferencia o sugerencia de
  herramientas (incluidos asistentes de IA).
- **Enmiendas**: se proponen por escrito indicando motivo e impacto en los artefactos, se
  registran en el Sync Impact Report y actualizan la versión:
  MAJOR (se elimina o redefine un principio), MINOR (se agrega un principio o sección),
  PATCH (aclaraciones, redacción, versiones del stack).
- **Cumplimiento**: `docs/analysis.md` verifica la consistencia de spec, plan y tasks con esta
  constitución antes de implementar; `docs/validation.md` verifica el cumplimiento final.

**Version**: 1.0.0 | **Ratified**: 2026-12-15 | **Last Amended**: 2026-12-15
