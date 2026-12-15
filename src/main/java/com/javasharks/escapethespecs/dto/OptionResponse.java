package com.javasharks.escapethespecs.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Opción de respuesta: letra y texto. */
@Schema(description = "Opción de respuesta de una pregunta")
public record OptionResponse(
        @Schema(description = "Letra de la opción", example = "B", allowableValues = {"A", "B", "C", "D"})
        String letter,

        @Schema(description = "Texto de la opción",
                example = "Establecer los principios, estándares y restricciones que guiarán el desarrollo.")
        String text) {
}
