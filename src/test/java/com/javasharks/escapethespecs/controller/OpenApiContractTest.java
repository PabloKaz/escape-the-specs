package com.javasharks.escapethespecs.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mantiene {@code docs/openapi.json} igual a la especificación que publica la aplicación (T050),
 * para que el contrato se pueda revisar sin levantar la API.
 *
 * <p>Para regenerar el archivo después de cambiar la API:
 * {@code ./mvnw verify -Dopenapi.export=true}.
 */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiContractTest {

    private static final Path EXPORTED = Path.of("docs", "openapi.json");

    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .build();

    @Autowired
    private MockMvc mvc;

    /** Especificación publicada, sin {@code servers}, que depende de dónde corre la aplicación. */
    private JsonNode publishedSpec() throws Exception {
        String body = new String(mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        ObjectNode spec = (ObjectNode) JSON.readTree(body);
        spec.remove("servers");
        return spec;
    }

    @Test
    @DisplayName("RF-009: docs/openapi.json coincide con la especificación que publica la API")
    void exportedSpecIsUpToDate() throws Exception {
        JsonNode published = publishedSpec();

        if (Boolean.getBoolean("openapi.export")) {
            Files.writeString(EXPORTED, JSON.writeValueAsString(published) + System.lineSeparator(),
                    StandardCharsets.UTF_8);
        }

        assertThat(EXPORTED).as("falta docs/openapi.json: generarlo con ./mvnw verify -Dopenapi.export=true").exists();
        JsonNode exported = JSON.readTree(Files.readString(EXPORTED, StandardCharsets.UTF_8));
        assertThat(exported)
                .as("docs/openapi.json está desactualizado: regenerarlo con ./mvnw verify -Dopenapi.export=true")
                .isEqualTo(published);
    }
}
