package com.javasharks.escapethespecs.architecture;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica la separación MVC de la constitución (principio III) leyendo los imports del código
 * fuente, sin dependencias adicionales (research.md R-10).
 */
class ArchitectureTest {

    private static final Path MAIN = Path.of("src", "main", "java", "com", "javasharks", "escapethespecs");

    private static final List<String> ALLOWED_PACKAGES =
            List.of("controller", "service", "model", "dto", "mapper", "repository", "exception");

    private static List<String> importsOf(String layer) throws IOException {
        List<String> violations = new ArrayList<>();
        try (Stream<Path> files = Files.walk(MAIN.resolve(layer))) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    if (line.startsWith("import ")) {
                        violations.add(file.getFileName() + ": " + line.trim());
                    }
                }
            }
        }
        return violations;
    }

    @Test
    @DisplayName("Principio III: el modelo no depende de Spring, de la web ni de otras capas")
    void modelIsFrameworkFree() throws IOException {
        assertThat(importsOf("model"))
                .noneMatch(line -> line.contains("org.springframework"))
                .noneMatch(line -> line.contains("jakarta.servlet"))
                .noneMatch(line -> line.contains(".controller.") || line.contains(".service.")
                        || line.contains(".dto.") || line.contains(".mapper.") || line.contains(".repository."));
    }

    @Test
    @DisplayName("Principio III: el servicio no conoce HTTP ni los DTOs")
    void serviceIsHttpFree() throws IOException {
        assertThat(importsOf("service"))
                .noneMatch(line -> line.contains("org.springframework.web"))
                .noneMatch(line -> line.contains("org.springframework.http"))
                .noneMatch(line -> line.contains("jakarta.servlet"))
                .noneMatch(line -> line.contains(".controller.") || line.contains(".dto.") || line.contains(".mapper."));
    }

    @Test
    @DisplayName("Principio III: las excepciones de dominio no dependen de HTTP")
    void exceptionsAreHttpFree() throws IOException {
        assertThat(importsOf("exception"))
                .noneMatch(line -> line.contains("org.springframework"));
    }

    @Test
    @DisplayName("Principio III: los DTOs no exponen el modelo")
    void dtosDoNotExposeModel() throws IOException {
        assertThat(importsOf("dto")).noneMatch(line -> line.contains(".model."));
    }

    @Test
    @DisplayName("Principio III: solo existen los paquetes permitidos por la constitución")
    void onlyAllowedPackages() throws IOException {
        try (Stream<Path> children = Files.list(MAIN)) {
            List<String> packages = children.filter(Files::isDirectory)
                    .map(path -> path.getFileName().toString()).toList();
            assertThat(ALLOWED_PACKAGES).containsAll(packages);
        }
    }

    @Test
    @DisplayName("Principio II: ningún DTO de consulta tiene un campo con la clave de respuesta")
    void queryDtosHaveNoKeyField() throws IOException {
        for (String dto : List.of("QuestionResponse", "OptionResponse", "RoomResponse", "GameResponse", "RoomSummaryResponse")) {
            String source = Files.readString(MAIN.resolve("dto").resolve(dto + ".java"), StandardCharsets.UTF_8);
            assertThat(source).as(dto).doesNotContainIgnoringCase("correctLetter").doesNotContain("Option correct");
        }
    }
}
