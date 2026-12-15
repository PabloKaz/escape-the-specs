# Especificación funcional: Escape the Specs — juego de trivia en formato sala de escape

**Rama de la feature**: `001-escape-room-trivia-api`

**Creada**: 2026-12-15

**Estado**: Aprobada — v1.2 (Clarification + ajuste del análisis de consistencia)

**Entrada**: Enunciado *Java Sharks · Escape the Specs* (secciones 3 a 7, RF-001 a RF-012 y RT-004 a
RT-006). Descripción resumida: "El jugador queda atrapado en un laboratorio virtual y debe superar
cinco salas respondiendo preguntas de opción múltiple sobre Spec-Driven Development. Cada error
consume intentos; si se agotan, pierde. Si responde correctamente las quince preguntas, escapa."

**Constitución aplicable**: `docs/constitution.md` v1.1.1

## Convenciones de este documento

- Cada especificación funcional tiene un identificador único `SPEC-xxx`, indica su **Origen** en el
  enunciado y define criterios de aceptación verificables con formato *Dado / Cuando / Entonces*,
  identificados como `SPEC-xxx.n`.
- Este documento describe **qué** debe hacer el sistema. **Cómo** se implementa (operaciones
  concretas, formatos de mensaje, códigos de estado, estructura del código) se define en
  `docs/plan.md`.
- "Rechazar una operación" significa: no modificar ningún dato de la partida e informar al
  solicitante el motivo del rechazo.

## Clarifications

Registro completo, con opciones y justificación, en `docs/clarifications.md` (CLR-001 a CLR-018).

### Session 2026-12-15

- Q: ¿Una opción que no es A, B, C ni D consume un intento? → A: No; se rechaza como error de
  formato sin consumir intentos ni revelar la correcta (CLR-001).
- Q: ¿La respuesta debe indicar a qué pregunta responde? → A: Sí; si no es la pregunta actual se
  rechaza sin consumir intentos (CLR-002).
- Q: ¿Cómo se verifica que no se accede a salas bloqueadas? → A: Con una consulta de sala por número
  que informa su estado y rechaza las bloqueadas (CLR-003).
- Q: ¿Se puede iniciar una partida nueva mientras otra sigue en curso? → A: Sí; las partidas son
  independientes y las terminadas siguen consultables (CLR-004).
- Q: ¿Qué significa "consultar su resultado" en RF-009? → A: La retroalimentación inmediata y,
  además, el resultado de la última respuesta incluido en el progreso (CLR-005).

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 — Jugar una pregunta (Prioridad: P1)

Como jugador, quiero iniciar una partida, ver la pregunta que me toca con sus cuatro opciones y
responderla, para saber si acerté y cuál era la respuesta correcta.

**Por qué esta prioridad**: es el ciclo mínimo del juego; sin él no existe nada que jugar.

**Prueba independiente**: iniciar una partida, consultar la primera pregunta, responderla una vez
bien y otra vez mal (en dos partidas distintas) y comprobar la retroalimentación.

**Escenarios de aceptación**:

1. **Dado** que no existe ninguna partida, **cuando** el jugador inicia una, **entonces** recibe un
   identificador nuevo, la partida está en curso, con 3 intentos y la primera pregunta de la
   *Constitution Room* como pregunta actual.
2. **Dado** una partida recién iniciada, **cuando** el jugador consulta la pregunta actual,
   **entonces** ve el enunciado y las opciones A, B, C y D, sin ninguna indicación de cuál es
   la correcta.
3. **Dado** una partida en la pregunta 1, **cuando** el jugador responde B, **entonces** se le
   informa que acertó, que la opción correcta era B, que conserva 3 intentos y que la pregunta
   actual pasa a ser la 2.
4. **Dado** una partida en la pregunta 1, **cuando** el jugador responde A, **entonces** se le
   informa que falló, que la opción correcta era B, que le quedan 2 intentos y que la pregunta
   actual sigue siendo la 1.

Especificaciones cubiertas: SPEC-001, SPEC-003, SPEC-004, SPEC-006, SPEC-013, SPEC-018.

---

### Historia de usuario 2 — Atravesar las cinco salas y escapar (Prioridad: P1)

Como jugador, quiero avanzar sala por sala hasta responder correctamente las quince preguntas,
para escapar del laboratorio.

**Por qué esta prioridad**: define la condición de victoria y la progresión, que son el objetivo
del juego.

**Prueba independiente**: jugar una partida completa respondiendo siempre la opción correcta y
comprobar el desbloqueo de cada sala y la victoria final.

**Escenarios de aceptación**:

1. **Dado** una partida que respondió correctamente las preguntas 1 y 2, **cuando** responde
   correctamente la 3, **entonces** la *Specification Room* queda desbloqueada, la pregunta actual
   pasa a ser la 4 y los intentos vuelven a 3.
2. **Dado** una partida en la pregunta 15, **cuando** el jugador la responde correctamente,
   **entonces** la partida termina con estado `WON`, se informa que escapó del laboratorio y
   constan 5 salas completadas.

Especificaciones cubiertas: SPEC-002, SPEC-005, SPEC-007, SPEC-009.

---

### Historia de usuario 3 — Perder y volver a intentar (Prioridad: P2)

Como jugador, quiero que la partida termine si agoto los intentos de una sala y poder empezar una
partida nueva desde cero.

**Por qué esta prioridad**: completa las reglas del juego (derrota) y el ciclo de rejugabilidad.

**Prueba independiente**: fallar tres veces en una sala, comprobar la derrota y que no se aceptan
más respuestas, e iniciar otra partida.

**Escenarios de aceptación**:

1. **Dado** una partida con 1 intento restante, **cuando** el jugador responde incorrectamente,
   **entonces** la partida termina con estado `LOST` y se informa que el laboratorio quedó
   bloqueado.
2. **Dado** una partida terminada, **cuando** el jugador intenta responder, **entonces** la
   operación se rechaza y el estado no cambia.
3. **Dado** una partida terminada, **cuando** el jugador inicia una nueva, **entonces** obtiene un
   identificador distinto, en la primera sala, con 3 intentos y sin progreso.

Especificaciones cubiertas: SPEC-008, SPEC-010, SPEC-016.

---

### Historia de usuario 4 — Consultar progreso y resultado (Prioridad: P2)

Como jugador, quiero consultar en cualquier momento cómo va mi partida y, al terminar, su
resultado final.

**Por qué esta prioridad**: es obligatorio (RF-008, RF-012) y permite jugar sin interfaz gráfica.

**Prueba independiente**: realizar varias respuestas y comprobar después de cada una que el
progreso refleja exactamente lo ocurrido; terminar la partida y consultar el resultado.

**Escenarios de aceptación**:

1. **Dado** una partida con 2 preguntas respondidas correctamente y 1 error, **cuando** el jugador
   consulta el progreso, **entonces** ve sala 1, pregunta actual 3, 2 preguntas completadas,
   0 salas completadas, 2 intentos y estado `IN_PROGRESS`.
2. **Dado** una partida terminada en derrota en la sala 3, **cuando** el jugador consulta el
   resultado final, **entonces** ve el identificador, `LOST` y 2 salas completadas.

Especificaciones cubiertas: SPEC-014, SPEC-015.

---

### Historia de usuario 5 — Integridad del juego (Prioridad: P3)

Como organizador, quiero que el juego no se pueda saltear ni manipular: sin acceso a salas
bloqueadas, sin respuestas reveladas antes de tiempo, sin que una partida afecte a otra y con
rechazo de pedidos inválidos.

**Por qué esta prioridad**: protege las reglas; no agrega flujo nuevo, pero su ausencia
invalidaría el juego.

**Prueba independiente**: intentar acceder a una sala bloqueada, enviar opciones inválidas, operar
sobre una partida inexistente y jugar dos partidas intercaladas.

**Escenarios de aceptación**:

1. **Dado** una partida en la sala 1, **cuando** el jugador intenta acceder a la sala 3,
   **entonces** la operación se rechaza indicando que la sala está bloqueada.
2. **Dado** dos partidas en curso, **cuando** el jugador falla en una, **entonces** los intentos
   de la otra no cambian.

Especificaciones cubiertas: SPEC-011, SPEC-012, SPEC-017, SPEC-018, SPEC-019.

---

### Casos borde

- Respuesta con una opción que no es A, B, C ni D, o sin opción → se rechaza sin consumir
  intentos (SPEC-012).
- Respuesta que indica una pregunta distinta de la actual (por ejemplo, un envío repetido) → se
  rechaza sin consumir intentos (SPEC-012).
- Respuesta o consulta sobre una partida que no existe → se rechaza informando que no existe
  (SPEC-019).
- Respuesta sobre una partida terminada → se rechaza (SPEC-010).
- Consulta de la pregunta actual en una partida terminada → no hay pregunta actual; se informa el
  estado final (SPEC-003).
- Consulta del resultado final de una partida en curso → se rechaza indicando que aún no terminó
  (SPEC-015).
- Error en la última pregunta de una sala con 1 intento restante → derrota; no se desbloquea la
  sala siguiente (SPEC-008).
- Dos respuestas simultáneas sobre la misma partida → se procesan de a una; el resultado equivale
  a procesarlas en secuencia (SPEC-017).
- El jugador falla, ve la opción correcta y la usa en el siguiente intento → permitido por las
  reglas (nota funcional de RF-004).

## Requerimientos *(obligatorio)*

### Especificaciones funcionales

#### SPEC-001 — Inicio de partida

El sistema MUST permitir iniciar una partida nueva. Al iniciarla, crea una partida con un
identificador único, estado `IN_PROGRESS`, la sala 1 habilitada y las salas 2 a 5 bloqueadas,
3 intentos disponibles, ninguna pregunta completada y la pregunta 1 como pregunta actual.

*Origen*: RF-001, RF-002.1, RF-005.1.

**Criterios de aceptación**

- **SPEC-001.1** — **Dado** el sistema en funcionamiento, **cuando** se inicia una partida,
  **entonces** la respuesta incluye un identificador de partida, estado `IN_PROGRESS`, sala actual
  1, pregunta actual 1 y 3 intentos restantes.
- **SPEC-001.2** — **Dado** una partida recién iniciada, **cuando** se consulta su progreso,
  **entonces** muestra 0 preguntas completadas y 0 salas completadas.
- **SPEC-001.3** — **Dado** que se inician 100 partidas, **cuando** se comparan sus
  identificadores, **entonces** no hay dos iguales.

#### SPEC-002 — Estructura del juego y banco de preguntas

El juego MUST tener exactamente 5 salas, en este orden: 1 *Constitution Room*, 2 *Specification
Room*, 3 *Clarification Room*, 4 *Planning Room*, 5 *Validation Room*. Cada sala MUST contener
exactamente 3 preguntas en orden fijo; cada pregunta MUST tener un identificador único, un
enunciado, exactamente 4 opciones identificadas A, B, C y D, y exactamente una opción correcta.
Los textos de preguntas y opciones MUST ser idénticos a los del enunciado (Anexo A).

*Origen*: secciones 3.1 y 5 del enunciado, RF-002.2, RF-003.

**Criterios de aceptación**

- **SPEC-002.1** — **Dado** el banco de preguntas cargado, **cuando** se lo inspecciona,
  **entonces** contiene 5 salas con los nombres y el orden indicados y 3 preguntas por sala
  (15 en total), cada una con 4 opciones y una única correcta.
- **SPEC-002.2** — **Dado** el banco cargado, **cuando** se compara cada pregunta con el Anexo A,
  **entonces** enunciado, opciones y opción correcta coinciden en las 15 preguntas.
- **SPEC-002.3** — **Dado** el banco cargado, **cuando** se listan los identificadores de las 15
  preguntas, **entonces** no hay duplicados.

#### SPEC-003 — Presentación de la pregunta actual

El sistema MUST permitir consultar la pregunta actual de una partida en curso: identificador de la
pregunta, número y nombre de la sala, posición de la pregunta dentro de la sala (1 a 3),
enunciado y las 4 opciones. Solo se presenta la pregunta que corresponde al progreso actual.
Si la partida terminó, no hay pregunta actual y se informa su estado final.

*Origen*: RF-002.2, RF-003, RF-009.

**Criterios de aceptación**

- **SPEC-003.1** — **Dado** una partida recién iniciada, **cuando** se consulta la pregunta
  actual, **entonces** se recibe la pregunta 1 de la sala 1 (*Constitution Room*), posición 1, con
  su enunciado y 4 opciones A–D.
- **SPEC-003.2** — **Dado** una partida que respondió correctamente las preguntas 1 a 4,
  **cuando** se consulta la pregunta actual, **entonces** se recibe la pregunta 5 (sala 2,
  posición 2).
- **SPEC-003.3** — **Dado** una partida con estado `WON` o `LOST`, **cuando** se consulta la
  pregunta actual, **entonces** no se presenta ninguna pregunta y se informa el estado final.

#### SPEC-004 — Respuesta correcta

Cuando el jugador responde correctamente la pregunta actual, el sistema MUST informar el acierto y
la opción correcta, registrar la pregunta como completada, conservar los intentos restantes y
habilitar la pregunta siguiente de la misma sala (si la sala no terminó; ver SPEC-005 y SPEC-009).

*Origen*: RF-002.3, RF-004.1, RF-005.2.

**Criterios de aceptación**

- **SPEC-004.1** — **Dado** una partida en la pregunta 1 con 3 intentos, **cuando** responde B,
  **entonces** se informa acierto, opción correcta B, 3 intentos y pregunta actual 2.
- **SPEC-004.2** — **Dado** una partida en la pregunta 2 con 2 intentos, **cuando** responde C,
  **entonces** se informa acierto, conserva 2 intentos y la pregunta 2 figura como completada.

#### SPEC-005 — Completar una sala y desbloquear la siguiente

Cuando el jugador responde correctamente la tercera pregunta de una sala que no es la última, el
sistema MUST marcar la sala como completada, desbloquear la sala siguiente, establecer como
pregunta actual la primera de esa sala y restablecer los intentos a 3.

*Origen*: RF-002.4, RF-005.4, RT-004.3.

**Criterios de aceptación**

- **SPEC-005.1** — **Dado** una partida en la pregunta 3 con 1 intento restante, **cuando**
  responde D, **entonces** la sala 1 figura como completada, la sala actual es 2, la pregunta
  actual es la 4 y hay 3 intentos.
- **SPEC-005.2** — **Dado** una partida que completó la sala 2, **cuando** se consulta el
  progreso, **entonces** muestra 2 salas completadas y sala actual 3.

#### SPEC-006 — Respuesta incorrecta

Cuando el jugador responde incorrectamente la pregunta actual y aún le quedan intentos, el sistema
MUST informar el error y la opción correcta, descontar 1 intento y mantener la misma pregunta como
pregunta actual, sin registrarla como completada.

*Origen*: RF-004.2, RF-005.2.

**Criterios de aceptación**

- **SPEC-006.1** — **Dado** una partida en la pregunta 1 con 3 intentos, **cuando** responde A,
  **entonces** se informa error, opción correcta B, 2 intentos y la pregunta actual sigue siendo 1.
- **SPEC-006.2** — **Dado** la situación anterior, **cuando** a continuación responde B,
  **entonces** se informa acierto y conserva 2 intentos.

#### SPEC-007 — Intentos compartidos dentro de la sala

Los intentos MUST compartirse entre las tres preguntas de una sala: un error en cualquiera de ellas
descuenta del mismo contador, que solo se restablece al pasar a la sala siguiente.

*Origen*: RF-005.1 a RF-005.4 (incluido su ejemplo); clarificación CLR-008.

**Criterios de aceptación**

- **SPEC-007.1** — **Dado** una partida nueva, **cuando** responde: P1 correcta, P2 incorrecta,
  P2 correcta, P3 correcta, **entonces** los intentos después de cada respuesta son 3, 2, 2 y 3
  (este último ya en la sala 2), reproduciendo el ejemplo de RF-005.
- **SPEC-007.2** — **Dado** una partida que falló una vez en P1 y una vez en P2, **cuando**
  consulta el progreso estando en P2, **entonces** tiene 1 intento.

#### SPEC-008 — Derrota por agotar intentos

Cuando una respuesta incorrecta deja los intentos de la sala en 0, el sistema MUST finalizar la
partida con estado `LOST`, informar que el laboratorio quedó bloqueado y no permitir continuar.

*Origen*: RF-004.2, RF-005.5, RF-006; clarificación CLR-009.

**Criterios de aceptación**

- **SPEC-008.1** — **Dado** una partida con 1 intento, **cuando** responde incorrectamente,
  **entonces** la retroalimentación informa error, la opción correcta, 0 intentos y estado `LOST`,
  con un mensaje de laboratorio bloqueado.
- **SPEC-008.2** — **Dado** una partida en la sala 3 que pierde, **cuando** se consulta el
  progreso, **entonces** muestra estado `LOST`, sala 3 y 2 salas completadas.

#### SPEC-009 — Victoria

Cuando el jugador responde correctamente la pregunta 15, el sistema MUST finalizar la partida con
estado `WON`, registrar 5 salas completadas e informar que escapó del laboratorio.

*Origen*: RF-004.1, RF-006.

**Criterios de aceptación**

- **SPEC-009.1** — **Dado** una partida en la pregunta 15, **cuando** responde D, **entonces** la
  retroalimentación informa acierto, estado `WON` y un mensaje de escape del laboratorio.
- **SPEC-009.2** — **Dado** una partida ganada, **cuando** se consulta el progreso, **entonces**
  muestra 15 preguntas completadas, 5 salas completadas y estado `WON`.

#### SPEC-010 — Una partida terminada no admite respuestas

El sistema MUST rechazar toda respuesta enviada a una partida con estado `WON` o `LOST`, sin
modificar su estado.

*Origen*: RF-006.

**Criterios de aceptación**

- **SPEC-010.1** — **Dado** una partida `LOST`, **cuando** se envía una respuesta, **entonces** la
  operación se rechaza indicando que la partida terminó, y el progreso no cambia.
- **SPEC-010.2** — **Dado** una partida `WON`, **cuando** se envía una respuesta, **entonces** la
  operación se rechaza y la partida sigue en `WON`.

#### SPEC-011 — Acceso a salas bloqueadas

El sistema MUST permitir consultar una sala por su número e informar su nombre y si está
completada, en curso o bloqueada. Las preguntas de una sala bloqueada MUST NOT ser accesibles: la
consulta de una sala bloqueada se rechaza indicando que está bloqueada. Una sala bloqueada
tampoco puede responderse, ya que solo se responde la pregunta actual (SPEC-012).

*Origen*: RF-002.1, RF-002.5, RT-005; clarificación CLR-003.

**Criterios de aceptación**

- **SPEC-011.1** — **Dado** una partida en la sala 1, **cuando** se consulta la sala 3,
  **entonces** la operación se rechaza indicando que la sala está bloqueada y no se muestra
  ninguna de sus preguntas.
- **SPEC-011.2** — **Dado** una partida en la sala 2, **cuando** se consulta la sala 1,
  **entonces** se informa que está completada; **cuando** se consulta la sala 2, se informa que
  está en curso.
- **SPEC-011.3** — **Dado** cualquier partida, **cuando** se consulta una sala con número fuera
  del rango 1–5, **entonces** la operación se rechaza indicando que la sala no existe.

#### SPEC-012 — Validación de la respuesta enviada

Una respuesta MUST indicar la pregunta a la que responde y una opción. La opción se interpreta
ignorando espacios alrededor y sin distinguir mayúsculas de minúsculas. El sistema MUST rechazar,
sin consumir intentos ni modificar el progreso: (a) una opción ausente o distinta de A, B, C o D;
(b) una respuesta que indica una pregunta distinta de la pregunta actual.

*Origen*: RF-002.3, RF-002.5, RF-004; clarificaciones CLR-001, CLR-002 y CLR-011.

**Criterios de aceptación**

- **SPEC-012.1** — **Dado** una partida con 3 intentos, **cuando** responde la opción "E",
  **entonces** la operación se rechaza indicando opción inválida y conserva 3 intentos.
- **SPEC-012.2** — **Dado** una partida en la pregunta 2, **cuando** envía una respuesta para la
  pregunta 1, **entonces** la operación se rechaza indicando que no es la pregunta actual y el
  progreso no cambia.
- **SPEC-012.3** — **Dado** una partida en la pregunta 1, **cuando** envía una respuesta para la
  pregunta 7 (de una sala bloqueada), **entonces** la operación se rechaza y los intentos no
  cambian.
- **SPEC-012.4** — **Dado** una partida en la pregunta 1, **cuando** responde `" b "` (minúscula y
  con espacios), **entonces** la respuesta se procesa como la opción B y se informa acierto.

#### SPEC-013 — Retroalimentación de cada respuesta

Después de procesar cada respuesta válida, el sistema MUST informar: si fue correcta, cuál era la
opción correcta (letra y texto), cuántos intentos quedan y el estado actualizado de la partida
(estado, sala actual y pregunta actual), junto con un mensaje en español para el jugador.

*Origen*: RF-011, RF-004.1, RF-004.2; clarificaciones CLR-012 y CLR-015.

**Criterios de aceptación**

- **SPEC-013.1** — **Dado** cualquier respuesta válida, **cuando** se procesa, **entonces** la
  retroalimentación contiene: resultado (acierto o error), opción correcta con su letra y su texto, intentos restantes,
  estado de la partida, sala actual y pregunta actual (vacía si la partida terminó).
- **SPEC-013.2** — **Dado** una respuesta correcta que completa una sala, **cuando** se procesa,
  **entonces** la retroalimentación ya refleja la sala nueva y los intentos restablecidos a 3.

#### SPEC-014 — Consulta del progreso y estado de la partida

El sistema MUST permitir consultar en cualquier momento: identificador de partida, estado, sala
actual, pregunta actual, preguntas completadas correctamente (identificadores y cantidad),
cantidad de salas completadas, intentos restantes, el resultado de la última respuesta procesada,
si la hubo, y un mensaje para el jugador acorde al estado (en particular, que escapó o que el
laboratorio quedó bloqueado, RF-006). La información MUST reflejar todas las operaciones anteriores
de esa partida.

*Origen*: RF-008, RF-009, RT-004, RT-004.4; clarificaciones CLR-005 y CLR-006.

**Criterios de aceptación**

- **SPEC-014.1** — **Dado** una partida con P1 y P2 correctas y un error en P3, **cuando** se
  consulta el progreso, **entonces** muestra estado `IN_PROGRESS`, sala 1, pregunta actual 3,
  preguntas completadas [1, 2], 0 salas completadas y 2 intentos.
- **SPEC-014.2** — **Dado** una secuencia de 5 respuestas, **cuando** se consulta el progreso
  después de cada una, **entonces** cada consulta coincide con la retroalimentación de la
  respuesta inmediatamente anterior.
- **SPEC-014.3** — **Dado** una partida cuya última respuesta fue un error en P3, **cuando** se
  consulta el progreso, **entonces** el resultado de la última respuesta indica error y opción
  correcta D (información ya revelada).

#### SPEC-015 — Resultado final

Para una partida terminada, el sistema MUST permitir consultar su identificador, su resultado
(`WON` o `LOST`) y la cantidad de salas completadas. Para una partida en curso, la consulta del
resultado final se rechaza indicando que la partida no terminó.

*Origen*: RF-012, RF-009; clarificación CLR-007.

**Criterios de aceptación**

- **SPEC-015.1** — **Dado** una partida ganada, **cuando** se consulta el resultado final,
  **entonces** se obtiene su identificador, `WON` y 5 salas completadas.
- **SPEC-015.2** — **Dado** una partida perdida en la sala 1, **cuando** se consulta el resultado
  final, **entonces** se obtiene `LOST` y 0 salas completadas.
- **SPEC-015.3** — **Dado** una partida en curso, **cuando** se consulta el resultado final,
  **entonces** la operación se rechaza indicando que la partida aún no terminó.

#### SPEC-016 — Nueva partida

En cualquier momento, y en particular tras una victoria o derrota, el sistema MUST permitir iniciar
otra partida, con identificador nuevo, desde la sala 1, con 3 intentos y sin progreso. La partida
anterior no se reutiliza ni se modifica y sigue pudiendo consultarse.

*Origen*: RF-007; clarificación CLR-004.

**Criterios de aceptación**

- **SPEC-016.1** — **Dado** una partida `LOST`, **cuando** se inicia una nueva, **entonces** la
  nueva tiene un identificador distinto, estado `IN_PROGRESS`, sala 1, pregunta 1 y 3 intentos.
- **SPEC-016.2** — **Dado** la situación anterior, **cuando** se consulta la partida perdida,
  **entonces** sigue en `LOST` con su progreso original.

#### SPEC-017 — Independencia y consistencia del estado entre partidas

Cada partida MUST mantener su propio estado durante la ejecución de la aplicación: ninguna
operación sobre una partida puede modificar otra. Las operaciones concurrentes sobre una misma
partida MUST producir el mismo resultado que si se hubieran procesado de a una.

*Origen*: RF-001, RT-004.1, RT-004.4, RT-004.5; clarificación CLR-013.

**Criterios de aceptación**

- **SPEC-017.1** — **Dado** dos partidas A y B recién iniciadas, **cuando** A responde
  incorrectamente dos veces, **entonces** A tiene 1 intento y B conserva 3 intentos y su pregunta 1.
- **SPEC-017.2** — **Dado** dos partidas en salas distintas, **cuando** se intercalan respuestas
  de ambas, **entonces** el progreso de cada una refleja solo sus propias respuestas.
- **SPEC-017.3** — **Dado** una partida con 3 intentos en la pregunta 1, **cuando** se envían
  simultáneamente 10 respuestas incorrectas a esa pregunta, **entonces** la partida termina en
  `LOST` tras exactamente 3 errores procesados y las demás respuestas se rechazan por partida
  terminada.

#### SPEC-018 — Protección de las respuestas correctas

Ninguna consulta (partida iniciada, pregunta actual, sala, progreso, estado o resultado) MUST
incluir la opción correcta de una pregunta que el jugador todavía no respondió. La opción correcta
de una pregunta MUST comunicarse por primera vez en la retroalimentación de una respuesta a esa
pregunta. La validación MUST basarse exclusivamente en la clave guardada por el sistema y en la
opción elegida por el jugador.

*Origen*: RF-003, RF-004.3, RT-006.1 a RT-006.4, condiciones generales 4 a 6.

**Criterios de aceptación**

- **SPEC-018.1** — **Dado** una partida nueva, **cuando** se recorren las 15 preguntas
  respondiendo siempre correctamente y antes de cada respuesta se consultan la pregunta actual, la
  sala y el progreso, **entonces** ninguna de esas consultas contiene la opción correcta de la
  pregunta pendiente.
- **SPEC-018.2** — **Dado** una partida en la pregunta 1, **cuando** el jugador envía, además de
  su opción, cualquier dato adicional que afirme cuál es la correcta, **entonces** el resultado se
  determina solo por la clave del sistema.
- **SPEC-018.3** — **Dado** una respuesta procesada a la pregunta 1, **cuando** se lee la
  retroalimentación, **entonces** incluye la opción correcta de la pregunta 1 y no la de la 2.

#### SPEC-019 — Partida inexistente

Toda operación sobre un identificador de partida que no existe MUST rechazarse indicando que la
partida no existe.

*Origen*: RF-008, RF-009 (operaciones por identificador); clarificación CLR-010.

**Criterios de aceptación**

- **SPEC-019.1** — **Dado** un identificador que no corresponde a ninguna partida, **cuando** se
  consulta su progreso, su pregunta actual, una sala o su resultado, o se envía una respuesta,
  **entonces** cada operación se rechaza indicando que la partida no existe.
- **SPEC-019.2** — **Dado** un identificador con formato inválido, **cuando** se usa en cualquier
  operación, **entonces** se rechaza indicando identificador inválido.

### Matriz de trazabilidad: requerimiento → especificación

| Requerimiento del enunciado | Especificaciones |
|---|---|
| RF-001 Inicio de partida | SPEC-001, SPEC-017 |
| RF-002 Navegación entre salas | SPEC-002, SPEC-003, SPEC-004, SPEC-005, SPEC-011, SPEC-012 |
| RF-003 Presentación de preguntas | SPEC-002, SPEC-003, SPEC-018 |
| RF-004 Validación de respuestas (004.1–004.3) | SPEC-004, SPEC-006, SPEC-008, SPEC-009, SPEC-012, SPEC-013, SPEC-018 |
| RF-005 Administración de intentos | SPEC-001, SPEC-004, SPEC-005, SPEC-006, SPEC-007, SPEC-008 |
| RF-006 Finalización de partida | SPEC-008, SPEC-009, SPEC-010 |
| RF-007 Nueva partida | SPEC-016 |
| RF-008 Consulta del progreso | SPEC-014, SPEC-019 |
| RF-009 Interacción mediante API | SPEC-001, SPEC-003, SPEC-011, SPEC-013, SPEC-014, SPEC-015, SPEC-016 |
| RF-010 Interfaz gráfica opcional | Fuera del alcance de esta feature (CLR-016) |
| RF-011 Retroalimentación | SPEC-013 |
| RF-012 Resultado final | SPEC-015 |
| RT-004 Gestión del estado | SPEC-005, SPEC-014, SPEC-017 |
| RT-005 Testing | Todas (cada SPEC tiene criterios automatizables) |
| RT-006 Protección de respuestas | SPEC-018 |

### Entidades clave

- **Partida**: sesión de juego independiente. Atributos: identificador único, estado
  (`IN_PROGRESS`, `WON`, `LOST`), sala actual, pregunta actual, preguntas completadas, salas
  completadas, intentos restantes de la sala actual, resultado de la última respuesta.
- **Sala**: número (1–5), nombre, temática y sus 3 preguntas en orden. Para cada partida, una sala
  está *completada*, *en curso* o *bloqueada*.
- **Pregunta**: identificador único, sala a la que pertenece, posición en la sala (1–3),
  enunciado, 4 opciones y la opción correcta (dato reservado del sistema).
- **Opción**: letra (A–D) y texto.
- **Respuesta del jugador**: pregunta a la que responde y opción elegida.
- **Retroalimentación**: resultado (acierto o error), opción correcta revelada, intentos restantes,
  estado actualizado y mensaje para el jugador.
- **Resultado final**: identificador de partida, resultado (`WON` o `LOST`) y salas completadas.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Un jugador puede completar una partida perfecta con 17 interacciones como máximo
  (iniciar, 15 respuestas y consultar el resultado), sin necesitar interfaz gráfica.
- **SC-002**: En el 100 % de las consultas realizadas antes de responder una pregunta, la opción
  correcta de esa pregunta está ausente.
- **SC-003**: Las 15 preguntas se presentan en el orden del enunciado y con texto idéntico en el
  100 % de las partidas.
- **SC-004**: Al menos 50 partidas jugadas en simultáneo terminan con el mismo progreso que si se
  hubieran jugado de a una (0 interferencias).
- **SC-005**: Cada acción del jugador obtiene respuesta en menos de 1 segundo en una ejecución
  local.
- **SC-006**: Un evaluador sin conocimiento previo del proyecto puede poner en marcha el juego y
  jugar una partida completa sin interfaz gráfica, siguiendo solo el README, en menos de 10 minutos.
- **SC-007**: El 100 % de las especificaciones tiene al menos una verificación automatizada
  exitosa, enlazada en `docs/validation.md`.

## Suposiciones y decisiones

Las suposiciones provisionales de la versión 1 (SUP-01 a SUP-11) se revisaron en la fase de
Clarification y quedaron confirmadas como decisiones formales en `docs/clarifications.md`:

| Suposición v1 | Decisión | Resumen |
|---|---|---|
| SUP-01 | CLR-001 | Una opción fuera de A–D se rechaza sin consumir intentos. |
| SUP-02 | CLR-002 | La respuesta indica la pregunta; si no es la actual, se rechaza. |
| SUP-03 | CLR-005, CLR-006 | Resultado de la última respuesta dentro del progreso; estado y progreso en una sola consulta. |
| SUP-04 | CLR-007 | El resultado final de una partida en curso se rechaza. |
| SUP-05 | CLR-004 | Se puede iniciar una partida nueva en cualquier momento; las terminadas siguen consultables. |
| SUP-06 | CLR-014 | Sin expiración ni límite de partidas; se pierden al reiniciar (RT-004). |
| SUP-07 | CLR-009 | Al perder, la sala actual es la de la derrota y no cuenta como completada. |
| SUP-08 | CLR-015 | Mensajes al jugador en español. |
| SUP-10 | CLR-016 | La interfaz gráfica queda fuera de esta feature. |
| SUP-11 | CLR-017 | No hay decisiones centrales de los organizadores a la fecha. |

Restricción que se mantiene como suposición de contexto:

- **SUP-09**: La interacción se realiza mediante una API REST (exigida por RF-009 y RT-003); su
  diseño concreto se define en `docs/plan.md`.

## Anexo A — Banco de preguntas (referencia para desarrolladores)

Fuente autoritativa: sección 5 del enunciado. Los textos completos de enunciados y opciones se
cargan literalmente desde esa fuente. Esta tabla es información reservada del developer: la
columna *Correcta* nunca se expone al jugador antes de responder (SPEC-018).

| N.º | Sala | Pos. | Enunciado (resumido) | Correcta |
|---|---|---|---|---|
| 1 | 1 Constitution Room | 1 | Propósito principal de una Constitution en SDD | B |
| 2 | 1 Constitution Room | 2 | Elemento que corresponde a una Constitution | C |
| 3 | 1 Constitution Room | 3 | Qué hacer si la IA contradice un principio de la Constitution | D |
| 4 | 2 Specification Room | 1 | Objetivo principal de una especificación funcional | A |
| 5 | 2 Specification Room | 2 | Mejor ejemplo de criterio de aceptación verificable | C |
| 6 | 2 Specification Room | 3 | Principio incumplido al definir clases antes del comportamiento | B |
| 7 | 3 Clarification Room | 1 | Mejor acción inicial ante "reservas de manera eficiente" | B |
| 8 | 3 Clarification Room | 2 | Qué hacer ante dos requerimientos contradictorios | C |
| 9 | 3 Clarification Room | 3 | Por qué resolver ambigüedades antes de implementar | D |
| 10 | 4 Planning Room | 1 | Propósito principal del Technical Plan | B |
| 11 | 4 Planning Room | 2 | Secuencia que representa mejor un proceso SDD | C |
| 12 | 4 Planning Room | 3 | Por qué dividir el plan técnico en tareas concretas | A |
| 13 | 5 Validation Room | 1 | Pruebas que pasan pero contradicen la especificación | C |
| 14 | 5 Validation Room | 2 | Objetivo de analizar consistencia entre Spec, Plan y Tasks | B |
| 15 | 5 Validation Room | 3 | Qué hacer con código de IA no contemplado en la spec | D |
