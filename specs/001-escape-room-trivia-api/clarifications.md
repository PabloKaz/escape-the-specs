# Clarificaciones: Escape the Specs

**Feature**: `001-escape-room-trivia-api`
**Fecha de la sesión**: 2026-12-15
**Especificación afectada**: `docs/spec.md`
**Constitución aplicable**: `docs/constitution.md` v1.1.0 (principio VI: clarificar antes de implementar)

## 1. Propósito y método

Este documento registra las ambigüedades, omisiones y posibles contradicciones detectadas en el
enunciado, junto con la decisión tomada para cada una. Ninguna regla de negocio se implementa si no
está en la especificación o en este documento.

**Método**

1. Se leyó el enunciado completo y la especificación v1 buscando ambigüedades con la taxonomía de
   `/speckit-clarify`: alcance funcional, modelo de dominio, flujo de interacción, atributos de
   calidad, integraciones, casos borde, restricciones, terminología y señales de completitud.
2. Cada hallazgo se registró como `CLR-xxx` con: pregunta, fuente de la ambigüedad, opciones
   consideradas, decisión, justificación y artefactos impactados.
3. Las cinco de mayor impacto (impacto × incertidumbre) se formularon como preguntas formales de la
   sesión de clarificación y quedaron registradas en la sección *Clarifications* de `spec.md`.
4. Las decisiones se integraron en la especificación, reemplazando las suposiciones provisionales
   (`SUP-xx`) por referencias a estas clarificaciones.

**Autoridad de las decisiones**: el enunciado prevé que las decisiones de negocio se comuniquen de
forma centralizada (sección 9 y condición general 16). A la fecha de esta sesión no se recibió
ninguna decisión central, por lo que el developer, como responsable de la solución, tomó las
decisiones aplicando el criterio de menor sorpresa para el jugador y máxima fidelidad al texto del
enunciado. Si los organizadores comunican una decisión distinta, prevalece y se registra como
enmienda (ver CLR-017).

## 2. Resumen de decisiones

| ID | Tema | Decisión | Impacto |
|---|---|---|---|
| CLR-001 | Opción inválida | Se rechaza sin consumir intentos | Alto |
| CLR-002 | Pregunta respondida | La respuesta indica la pregunta; si no es la actual, se rechaza | Alto |
| CLR-003 | Acceso a salas bloqueadas | Existe una consulta de sala; las bloqueadas se rechazan | Alto |
| CLR-004 | Nueva partida con otra en curso | Permitido; las partidas son independientes | Medio |
| CLR-005 | "Consultar su resultado" (RF-009) | Retroalimentación inmediata + última respuesta en el progreso | Medio |
| CLR-006 | "Estado" y "progreso" | Una misma consulta devuelve ambos | Bajo |
| CLR-007 | Resultado final de una partida en curso | Se rechaza | Medio |
| CLR-008 | Alcance de los "tres intentos" (RF-001 vs RF-005) | Intentos por sala, se restablecen al cambiar de sala | Alto |
| CLR-009 | Salas completadas y sala actual al perder | Solo cuentan las salas terminadas; la actual es la de la derrota | Medio |
| CLR-010 | Identificador inválido o inexistente | Dos rechazos distintos | Bajo |
| CLR-011 | Mayúsculas y espacios en la opción | Se normaliza (`" b "` equivale a `B`) | Bajo |
| CLR-012 | Forma de revelar la opción correcta | Letra y texto de la opción | Bajo |
| CLR-013 | Respuestas simultáneas a una misma partida | Se procesan de a una | Medio |
| CLR-014 | Vigencia y cantidad de partidas | Sin expiración ni límite durante la ejecución | Bajo |
| CLR-015 | Idioma de los mensajes | Español | Bajo |
| CLR-016 | Interfaz gráfica | Fuera del alcance de la feature 001 | Medio |
| CLR-017 | Decisiones centrales de los organizadores | Ninguna recibida; procedimiento de incorporación definido | Bajo |
| CLR-018 | Ubicación de los artefactos SDD | `docs/` es el entregable; `specs/` es el espacio de trabajo de Spec Kit | Bajo |

## 3. Clarificaciones detalladas

### CLR-001 — ¿Una opción inválida consume un intento?

- **Fuente**: RF-004 ("seleccionará una de las cuatro opciones") y RF-005.2 ("cada respuesta
  incorrecta consume un intento"). El enunciado no dice qué ocurre si se envía algo que no es una de
  las cuatro opciones (una "E", un texto vacío o la ausencia de opción).
- **Opciones consideradas**:
  - A. Tratarla como respuesta incorrecta: consume un intento y revela la correcta.
  - B. Rechazarla como error de formato, sin consumir intentos ni revelar nada.
  - C. Ignorarla silenciosamente.
- **Decisión**: **B**.
- **Justificación**: una respuesta incorrecta es la elección de una de las cuatro opciones que no es
  la correcta; un valor fuera de A–D no es una elección. La opción A castigaría un error de tipeo y
  revelaría la clave sin una respuesta real; la C ocultaría el problema al jugador.
- **Impacto**: SPEC-012 (criterio SPEC-012.1), casos borde de `spec.md`.

### CLR-002 — ¿La respuesta debe indicar a qué pregunta responde?

- **Fuente**: RF-002.3 y RF-002.5. El enunciado dice que se responde la pregunta actual, pero no si
  el jugador debe indicarla. Sin esa indicación, un envío repetido (por ejemplo, un doble clic o un
  reintento de red) se aplicaría a la pregunta siguiente.
- **Opciones consideradas**:
  - A. La respuesta solo lleva la opción y se aplica siempre a la pregunta actual.
  - B. La respuesta lleva la pregunta y la opción; si la pregunta no es la actual, se rechaza sin
    consumir intentos.
  - C. La pregunta es opcional.
- **Decisión**: **B**.
- **Justificación**: evita que una respuesta pensada para una pregunta se aplique a otra, impide
  responder preguntas de salas bloqueadas y hace verificable RF-002.5. La opción C mantendría el
  riesgo de la A.
- **Impacto**: SPEC-012 (SPEC-012.2 y SPEC-012.3), SPEC-017.3.

### CLR-003 — ¿Cómo se materializa "no se permitirá acceder directamente a salas bloqueadas"?

- **Fuente**: RF-002.5 y RT-005 ("rechazo de acceso a salas bloqueadas" es un escenario de prueba
  obligatorio). Si la API solo expone la pregunta actual, no existe ninguna forma de *intentar*
  acceder a una sala bloqueada, y el escenario obligatorio no se podría probar.
- **Opciones consideradas**:
  - A. No exponer salas: el bloqueo queda implícito.
  - B. Exponer una consulta de sala por número que informa nombre y estado (completada, en curso o
    bloqueada) y rechaza las salas bloqueadas.
  - C. Exponer las preguntas de cualquier sala desbloqueada.
- **Decisión**: **B**.
- **Justificación**: hace explícito y verificable el rechazo exigido por RT-005 sin exponer
  preguntas fuera de orden (la C contradiría RF-003: "solo se presentará la pregunta
  correspondiente al progreso actual").
- **Impacto**: SPEC-011 (SPEC-011.1 a SPEC-011.3); contrato de la API en `plan.md`.

### CLR-004 — ¿Se puede iniciar una partida nueva si hay otra en curso?

- **Fuente**: RF-007 ("tras victoria o derrota podrá iniciarse otra partida"). No aclara si antes
  de terminar también se puede.
- **Opciones consideradas**:
  - A. Permitirlo siempre; cada partida es independiente.
  - B. Permitirlo solo cuando la partida anterior terminó.
  - C. Permitirlo y dar por abandonada la anterior.
- **Decisión**: **A**.
- **Justificación**: el sistema no identifica jugadores (no hay autenticación, ver constitución),
  así que no hay forma de saber cuál es "la partida anterior" de un jugador; B y C no son
  implementables sin inventar identidad. RF-001 y RT-004.5 exigen además estado independiente por
  partida. Las partidas terminadas siguen consultables.
- **Impacto**: SPEC-016, SPEC-017.

### CLR-005 — ¿Qué significa "consultar su resultado" en RF-009?

- **Fuente**: RF-009 enumera "enviar respuestas, consultar su resultado y el progreso". No queda
  claro si el resultado de una respuesta debe poder consultarse después, además de recibirse al
  responder.
- **Opciones consideradas**:
  - A. Solo la retroalimentación inmediata al responder.
  - B. La retroalimentación inmediata y, además, el resultado de la última respuesta dentro del
    progreso.
  - C. Un historial completo de todas las respuestas.
- **Decisión**: **B**.
- **Justificación**: cubre la lectura literal ("consultar") sin agregar una funcionalidad no pedida
  (el historial de la C). El dato ya fue revelado al procesar la respuesta, así que incluirlo en el
  progreso no viola RT-006.3.
- **Impacto**: SPEC-013, SPEC-014 (SPEC-014.3).

### CLR-006 — ¿"Consultar su estado" y "consultar el progreso" son operaciones distintas?

- **Fuente**: RF-009 menciona ambas; RF-008 y RT-004 describen el mismo conjunto de datos.
- **Opciones consideradas**: A. Dos operaciones con datos superpuestos. B. Una sola consulta que
  devuelve estado y progreso.
- **Decisión**: **B**.
- **Justificación**: los datos exigidos son los mismos; duplicar la operación agregaría
  mantenimiento sin valor para el jugador (principio VII).
- **Impacto**: SPEC-014.

### CLR-007 — ¿Qué devuelve el resultado final de una partida que no terminó?

- **Fuente**: RF-012 ("al finalizar una partida, la API deberá permitir consultar...").
- **Opciones consideradas**: A. Rechazar indicando que la partida no terminó. B. Devolver el estado
  `IN_PROGRESS` como resultado parcial.
- **Decisión**: **A**.
- **Justificación**: el resultado final solo existe "al finalizar"; para el estado intermedio ya
  existe la consulta de progreso (CLR-006).
- **Impacto**: SPEC-015 (SPEC-015.3).

### CLR-008 — ¿Los tres intentos son por partida o por sala?

- **Fuente**: RF-001 dice que la partida comienza con "tres intentos disponibles", lo que podría
  leerse como un total por partida; RF-005 aclara que los intentos son por sala y se restablecen
  al cambiar de sala.
- **Opciones consideradas**: A. Tres intentos totales por partida. B. Tres intentos por sala,
  compartidos entre sus tres preguntas y restablecidos al pasar de sala.
- **Decisión**: **B**.
- **Justificación**: RF-005 es la regla específica y su ejemplo es inequívoco; RF-001 describe el
  estado inicial, que coincide con el de la primera sala. No hay contradicción real.
- **Impacto**: SPEC-001, SPEC-005, SPEC-007.

### CLR-009 — Al perder, ¿qué sala figura como actual y cuántas como completadas?

- **Fuente**: RF-012 pide informar la "cantidad de salas completadas" también en derrota.
- **Opciones consideradas**: A. Contar la sala donde se perdió como completada. B. Contar solo las
  salas cuyas tres preguntas se respondieron correctamente; la sala actual queda como la de la
  derrota.
- **Decisión**: **B**.
- **Justificación**: "completar una sala" está definido en RF-002.4 como responder correctamente
  sus tres preguntas.
- **Impacto**: SPEC-008 (SPEC-008.2), SPEC-015 (SPEC-015.2).

### CLR-010 — ¿Cómo se distingue un identificador inválido de uno inexistente?

- **Fuente**: el enunciado no trata identificadores erróneos.
- **Opciones consideradas**: A. Un único rechazo genérico. B. Rechazo por formato inválido y
  rechazo por partida inexistente, por separado.
- **Decisión**: **B**.
- **Justificación**: le dice al jugador si se equivocó al copiar el identificador o si la partida
  ya no existe (por ejemplo, tras un reinicio de la aplicación).
- **Impacto**: SPEC-019.

### CLR-011 — ¿Se aceptan opciones en minúscula o con espacios?

- **Fuente**: el enunciado identifica las opciones como "A, B, C y D" y la interfaz es opcional
  (se juega desde clientes HTTP donde se tipea a mano).
- **Opciones consideradas**: A. Aceptar solo mayúsculas exactas. B. Normalizar: ignorar espacios
  alrededor y mayúsculas/minúsculas.
- **Decisión**: **B**.
- **Justificación**: un jugador que escribe `b` eligió claramente la opción B; rechazarlo no protege
  ninguna regla y empeora la experiencia. Lo que no sea una de las cuatro letras sigue rechazándose
  (CLR-001).
- **Impacto**: SPEC-012 (SPEC-012.4).

### CLR-012 — ¿Cómo se comunica la opción correcta después de responder?

- **Fuente**: RF-004.1, RF-004.2 y RF-011 ("mostrará la opción correcta").
- **Opciones consideradas**: A. Solo la letra. B. Letra y texto de la opción.
- **Decisión**: **B**.
- **Justificación**: la nota funcional de RF-004 prevé que el jugador use la respuesta revelada en su
  siguiente intento; con el texto, la retroalimentación es autoexplicativa.
- **Impacto**: SPEC-013.

### CLR-013 — ¿Qué pasa con respuestas simultáneas a la misma partida?

- **Fuente**: RT-004.4 y RT-004.5 exigen estado consistente, pero no mencionan concurrencia.
- **Opciones consideradas**: A. Sin garantías. B. Procesar las operaciones de una misma partida de a
  una, con resultado equivalente a una ejecución secuencial.
- **Decisión**: **B**.
- **Justificación**: sin esta garantía, dos errores simultáneos podrían descontar un solo intento o
  dejar el contador en negativo, violando RF-005.
- **Impacto**: SPEC-017 (SPEC-017.3); decisión técnica en `plan.md`.

### CLR-014 — ¿Las partidas expiran o tienen un límite?

- **Fuente**: RT-004 permite cualquier mecanismo de estado en ejecución y no exige persistencia.
- **Opciones consideradas**: A. Sin expiración ni límite. B. Expiración por inactividad. C. Límite
  máximo de partidas.
- **Decisión**: **A**.
- **Justificación**: es un juego de uso local y evaluación; B y C agregan reglas no pedidas
  (principio VII). Se documenta como riesgo aceptado el crecimiento de memoria en ejecuciones muy
  largas.
- **Impacto**: suposiciones de `spec.md`, `plan.md` (riesgos).

### CLR-015 — ¿En qué idioma se escriben los mensajes al jugador?

- **Decisión**: español, igual que el enunciado y el banco de preguntas. Los nombres de las salas
  se mantienen en inglés, tal como figuran en el enunciado.
- **Impacto**: SPEC-013, constitución (sección 6).

### CLR-016 — ¿La interfaz gráfica forma parte de esta feature?

- **Fuente**: RF-010 y RT-002 la declaran opcional y sin puntaje.
- **Decisión**: queda fuera de la feature 001. Si se construye, será una feature posterior con su
  propia especificación, que solo consumirá las operaciones de esta API (principio VII).
- **Impacto**: alcance de `spec.md` y `plan.md`.

### CLR-017 — ¿Hay decisiones centrales de los organizadores que considerar?

- **Fuente**: sección 9 y condición general 16.
- **Decisión**: a la fecha no se recibió ninguna. Si llega alguna, se registrará aquí como `CLR`
  nueva citando su origen, se actualizará la especificación y se volverá a ejecutar el análisis de
  consistencia.
- **Impacto**: proceso.

### CLR-018 — ¿Dónde viven los artefactos SDD?

- **Fuente**: el enunciado exige los siete documentos en `docs/`; GitHub Spec Kit los genera en
  `.specify/memory/` y `specs/001-escape-room-trivia-api/`.
- **Decisión**: `docs/` es la versión entregable; los archivos de Spec Kit son el espacio de
  trabajo y se sincronizan con `docs/` al cerrar cada fase (constitución, sección 7).
- **Impacto**: proceso, README.

## 4. Cobertura de la revisión

| Categoría | Estado tras la sesión |
|---|---|
| Alcance funcional y comportamiento | Resuelto (CLR-004, CLR-016) |
| Modelo de dominio y ciclo de vida | Resuelto (CLR-008, CLR-009, CLR-014) |
| Flujo de interacción y estados de error | Resuelto (CLR-001, CLR-002, CLR-003, CLR-005, CLR-006, CLR-007, CLR-010) |
| Atributos de calidad (rendimiento, seguridad) | Claro en spec (SC-005, SPEC-018); concurrencia resuelta (CLR-013) |
| Integraciones y dependencias externas | Claro: no hay dependencias externas |
| Casos borde y manejo de fallos | Resuelto (CLR-001, CLR-002, CLR-011, CLR-013) |
| Restricciones y alternativas | Claro (constitución); interfaz gráfica resuelta (CLR-016) |
| Terminología | Claro (glosario de la constitución); idioma resuelto (CLR-015) |
| Señales de completitud | Claro: cada SPEC tiene criterios verificables |
| Pendientes | Ninguno de impacto alto |
