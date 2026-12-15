package com.javasharks.escapethespecs;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de Escape the Specs.
 *
 * <p>Los metadatos OpenAPI se declaran aquí para no agregar un paquete de configuración fuera de
 * las capas permitidas por la constitución (docs/analysis.md, hallazgo C2).
 */
@OpenAPIDefinition(info = @Info(
        title = "Escape the Specs API",
        version = "1.0.0",
        description = "Trivia en formato sala de escape sobre Spec-Driven Development. "
                + "Cinco salas, quince preguntas y tres intentos por sala. "
                + "Especificación: docs/spec.md"))
@SpringBootApplication
public class EscapeTheSpecsApplication {

    public static void main(String[] args) {
        SpringApplication.run(EscapeTheSpecsApplication.class, args);
    }
}
