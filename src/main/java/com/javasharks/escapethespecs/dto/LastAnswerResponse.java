package com.javasharks.escapethespecs.dto;

/**
 * Última respuesta procesada. Solo contiene una clave ya revelada por esa respuesta
 * (CLR-005, RT-006.3).
 */
public record LastAnswerResponse(
        String questionId,
        String selectedOption,
        boolean correct,
        OptionResponse correctOption) {
}
