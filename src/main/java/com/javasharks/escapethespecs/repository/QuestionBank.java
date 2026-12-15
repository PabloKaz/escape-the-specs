package com.javasharks.escapethespecs.repository;

import com.javasharks.escapethespecs.model.Option;
import com.javasharks.escapethespecs.model.OptionLetter;
import com.javasharks.escapethespecs.model.Question;
import com.javasharks.escapethespecs.model.Room;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Banco de preguntas inmutable cargado al iniciar desde {@code question-bank.json} (SPEC-002,
 * research.md R-04). Si el archivo no respeta la estructura del juego, la aplicación no arranca.
 */
@Component
public class QuestionBank {

    public static final String DEFAULT_RESOURCE = "question-bank.json";
    public static final int ROOM_COUNT = 5;

    private final List<Room> rooms;

    @Autowired
    public QuestionBank(ObjectMapper objectMapper) {
        this(objectMapper, DEFAULT_RESOURCE);
    }

    QuestionBank(ObjectMapper objectMapper, String resource) {
        try (InputStream input = new ClassPathResource(resource).getInputStream()) {
            BankDocument document = objectMapper.readValue(input, BankDocument.class);
            this.rooms = toRooms(document);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el banco de preguntas " + resource, e);
        }
    }

    public List<Room> rooms() {
        return rooms;
    }

    public int questionCount() {
        return rooms.stream().mapToInt(room -> room.questions().size()).sum();
    }

    private static List<Room> toRooms(BankDocument document) {
        if (document == null || document.rooms() == null || document.rooms().size() != ROOM_COUNT) {
            throw new IllegalStateException("El banco de preguntas debe tener exactamente " + ROOM_COUNT + " salas.");
        }
        List<Room> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        int globalNumber = 0;
        for (int r = 0; r < document.rooms().size(); r++) {
            RoomDocument roomDoc = document.rooms().get(r);
            if (roomDoc.number() != r + 1) {
                throw new IllegalStateException("Las salas deben estar numeradas de 1 a 5 en orden.");
            }
            List<Question> questions = new ArrayList<>();
            List<QuestionDocument> questionDocs = roomDoc.questions() == null ? List.of() : roomDoc.questions();
            for (int q = 0; q < questionDocs.size(); q++) {
                QuestionDocument questionDoc = questionDocs.get(q);
                globalNumber++;
                if (!ids.add(questionDoc.id())) {
                    throw new IllegalStateException("Identificador de pregunta duplicado: " + questionDoc.id());
                }
                questions.add(new Question(
                        questionDoc.id(),
                        globalNumber,
                        roomDoc.number(),
                        q + 1,
                        questionDoc.statement(),
                        toOptions(questionDoc),
                        OptionLetter.valueOf(questionDoc.correct())));
            }
            result.add(new Room(roomDoc.number(), roomDoc.name(), roomDoc.theme(), questions));
        }
        return List.copyOf(result);
    }

    private static List<Option> toOptions(QuestionDocument questionDoc) {
        Map<String, String> options = questionDoc.options();
        if (options == null || options.size() != Question.OPTIONS_PER_QUESTION) {
            throw new IllegalStateException("La pregunta " + questionDoc.id() + " debe tener 4 opciones.");
        }
        List<Option> result = new ArrayList<>();
        for (OptionLetter letter : OptionLetter.values()) {
            result.add(new Option(letter, options.get(letter.name())));
        }
        return result;
    }

    /** Estructura del archivo JSON; solo se usa para la carga. */
    record BankDocument(String source, List<RoomDocument> rooms) {
    }

    record RoomDocument(int number, String name, String theme, List<QuestionDocument> questions) {
    }

    record QuestionDocument(String id, String statement, Map<String, String> options, String correct) {
    }
}
