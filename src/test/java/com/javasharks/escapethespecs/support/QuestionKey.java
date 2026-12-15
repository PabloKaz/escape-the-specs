package com.javasharks.escapethespecs.support;

import com.javasharks.escapethespecs.model.OptionLetter;

import java.util.List;

/**
 * Clave de respuestas del Anexo A de la spec, transcrita de forma independiente del banco de
 * producción para poder verificarlo (SPEC-002.2).
 */
public final class QuestionKey {

    /** Una entrada del Anexo A: identificador, sala, enunciado, letra correcta y texto de la correcta. */
    public record Entry(String id, int room, String statement, OptionLetter correct, String correctText) {
    }

    public static final List<String> ROOM_NAMES = List.of(
            "Constitution Room", "Specification Room", "Clarification Room", "Planning Room", "Validation Room");

    public static final List<Entry> ENTRIES = List.of(
            new Entry("Q01", 1, "¿Cuál es el propósito principal de una Constitution en SDD?", OptionLetter.B,
                    "Establecer los principios, estándares y restricciones que guiarán el desarrollo."),
            new Entry("Q02", 1, "¿Cuál de los siguientes elementos corresponde a una Constitution?", OptionLetter.C,
                    "Una regla que establece que toda funcionalidad debe contar con pruebas automatizadas."),
            new Entry("Q03", 1, "Durante la implementación, una herramienta de IA propone una solución que contradice un principio establecido en la Constitution. ¿Qué debería hacerse?", OptionLetter.D,
                    "Revisar la solución y asegurar que respete los principios establecidos o gestionar explícitamente una modificación justificada."),
            new Entry("Q04", 2, "¿Cuál es el objetivo principal de una especificación funcional en SDD?", OptionLetter.A,
                    "Definir qué debe hacer el sistema y cómo verificar su comportamiento."),
            new Entry("Q05", 2, "¿Cuál de los siguientes es el mejor ejemplo de un criterio de aceptación verificable?", OptionLetter.C,
                    "Cuando un usuario ingresa una contraseña incorrecta tres veces consecutivas, su cuenta debe bloquearse durante cinco minutos."),
            new Entry("Q06", 2, "Durante la elaboración de una especificación, el equipo comienza a definir clases, métodos y estructuras internas antes de aclarar el comportamiento esperado. ¿Qué principio de SDD podría estar incumpliendo?", OptionLetter.B,
                    "Separar el QUÉ debe hacer el sistema del CÓMO se implementará."),
            new Entry("Q07", 3, "El cliente solicita: «El sistema debe permitir que los usuarios realicen reservas de manera eficiente». ¿Cuál sería la mejor acción inicial?", OptionLetter.B,
                    "Solicitar aclaraciones sobre las reglas de reserva y qué significa eficiencia en este contexto."),
            new Entry("Q08", 3, "Durante la fase de clarificación se detectan dos requerimientos contradictorios. ¿Qué debería hacerse?", OptionLetter.C,
                    "Resolver la contradicción con los responsables del requerimiento y actualizar la especificación."),
            new Entry("Q09", 3, "¿Por qué es importante resolver ambigüedades antes de implementar?", OptionLetter.D,
                    "Porque reduce el riesgo de implementar comportamientos incorrectos basados en suposiciones."),
            new Entry("Q10", 4, "¿Cuál es el propósito principal del Technical Plan?", OptionLetter.B,
                    "Definir cómo se implementará técnicamente la solución respetando las especificaciones y restricciones."),
            new Entry("Q11", 4, "¿Cuál de las siguientes secuencias representa mejor un proceso SDD?", OptionLetter.C,
                    "Constitution → Specification → Clarification → Planning → Tasks → Implementation → Validation."),
            new Entry("Q12", 4, "¿Por qué es importante dividir el plan técnico en tareas concretas?", OptionLetter.A,
                    "Porque permite organizar el trabajo, identificar dependencias y verificar el avance de la implementación."),
            new Entry("Q13", 5, "Una funcionalidad fue implementada y todas sus pruebas unitarias pasan, pero su comportamiento contradice la especificación aprobada. ¿Qué debería hacerse?", OptionLetter.C,
                    "Revisar la discrepancia y corregir la implementación o gestionar formalmente un cambio de especificación."),
            new Entry("Q14", 5, "¿Cuál es el objetivo de analizar la consistencia entre Specification, Plan y Tasks?", OptionLetter.B,
                    "Identificar contradicciones, omisiones y problemas de trazabilidad antes de implementar."),
            new Entry("Q15", 5, "Durante el desarrollo, un agente de IA genera código adicional que no está contemplado en las especificaciones. ¿Cuál es la acción más adecuada?", OptionLetter.D,
                    "Revisar el comportamiento adicional y determinar si debe eliminarse o incorporarse mediante un cambio de especificación aprobado."));

    private QuestionKey() {
    }

    /** Entrada por número global de pregunta (1–15). */
    public static Entry question(int number) {
        return ENTRIES.get(number - 1);
    }

    public static OptionLetter correct(int number) {
        return question(number).correct();
    }

    /** Una opción incorrecta para la pregunta indicada. */
    public static OptionLetter wrong(int number) {
        return correct(number) == OptionLetter.A ? OptionLetter.B : OptionLetter.A;
    }

    public static String id(int number) {
        return question(number).id();
    }
}
