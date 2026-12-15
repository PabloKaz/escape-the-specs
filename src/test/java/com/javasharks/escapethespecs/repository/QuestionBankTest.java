package com.javasharks.escapethespecs.repository;

import com.javasharks.escapethespecs.model.Option;
import com.javasharks.escapethespecs.model.OptionLetter;
import com.javasharks.escapethespecs.model.Question;
import com.javasharks.escapethespecs.model.Room;
import com.javasharks.escapethespecs.support.QuestionKey;
import com.javasharks.escapethespecs.support.TestBank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuestionBankTest {

    private final List<Room> rooms = TestBank.rooms();

    private List<Question> allQuestions() {
        return rooms.stream().flatMap(room -> room.questions().stream()).toList();
    }

    @Test
    @DisplayName("SPEC-002.1: 5 salas con los nombres y el orden del enunciado, 3 preguntas por sala, 15 en total")
    void hasFiveRoomsInOrderWithThreeQuestionsEach() {
        assertThat(rooms).extracting(Room::number).containsExactly(1, 2, 3, 4, 5);
        assertThat(rooms).extracting(Room::name).containsExactlyElementsOf(QuestionKey.ROOM_NAMES);
        assertThat(rooms).extracting(Room::theme).containsExactly(
                "Principios y restricciones",
                "Requerimientos y especificaciones",
                "Ambigüedades y clarificaciones",
                "Planificación y tareas",
                "Consistencia, implementación y validación");
        assertThat(rooms).allSatisfy(room -> assertThat(room.questions()).hasSize(3));
        assertThat(TestBank.bank().questionCount()).isEqualTo(15);
    }

    @Test
    @DisplayName("SPEC-002.1: cada pregunta tiene 4 opciones A–D con texto y una única correcta")
    void everyQuestionHasFourOptionsAndOneCorrect() {
        assertThat(allQuestions()).allSatisfy(question -> {
            assertThat(question.options()).extracting(Option::letter).containsExactly(OptionLetter.values());
            assertThat(question.options()).allSatisfy(option -> assertThat(option.text()).isNotBlank());
            assertThat(question.options()).filteredOn(option -> question.isCorrect(option.letter())).hasSize(1);
        });
    }

    @Test
    @DisplayName("SPEC-002.1: numeración global 1–15 y posición 1–3 dentro de cada sala")
    void numbersAndPositionsAreConsistent() {
        List<Question> questions = allQuestions();
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            assertThat(question.number()).isEqualTo(i + 1);
            assertThat(question.roomNumber()).isEqualTo(i / 3 + 1);
            assertThat(question.positionInRoom()).isEqualTo(i % 3 + 1);
        }
    }

    @Test
    @DisplayName("SPEC-002.2: enunciado, sala y opción correcta (letra y texto) coinciden con el Anexo A en las 15 preguntas")
    void matchesAnnexA() {
        List<Question> questions = allQuestions();
        assertThat(questions).hasSameSizeAs(QuestionKey.ENTRIES);
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            QuestionKey.Entry expected = QuestionKey.ENTRIES.get(i);
            assertThat(question.id()).isEqualTo(expected.id());
            assertThat(question.roomNumber()).isEqualTo(expected.room());
            assertThat(question.statement()).isEqualTo(expected.statement());
            assertThat(question.correctLetter()).as("clave de %s", expected.id()).isEqualTo(expected.correct());
            assertThat(question.correctOption().text()).isEqualTo(expected.correctText());
        }
    }

    @Test
    @DisplayName("SPEC-002.3: los identificadores de las 15 preguntas son únicos (Q01–Q15)")
    void idsAreUnique() {
        assertThat(allQuestions()).extracting(Question::id)
                .doesNotHaveDuplicates()
                .containsExactly("Q01", "Q02", "Q03", "Q04", "Q05", "Q06", "Q07", "Q08",
                        "Q09", "Q10", "Q11", "Q12", "Q13", "Q14", "Q15");
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "banks/four-rooms.json",
            "banks/duplicate-id.json",
            "banks/three-options.json",
            "banks/two-questions.json",
            "banks/missing.json"})
    @DisplayName("SPEC-002: un banco que no respeta la estructura del juego impide el arranque")
    void invalidBankFailsFast(String resource) {
        assertThatThrownBy(() -> new QuestionBank(JsonMapper.builder().build(), resource))
                .isInstanceOfAny(IllegalStateException.class, IllegalArgumentException.class,
                        java.io.UncheckedIOException.class);
    }
}
