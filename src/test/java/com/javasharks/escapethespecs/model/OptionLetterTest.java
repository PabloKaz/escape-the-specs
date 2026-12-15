package com.javasharks.escapethespecs.model;

import com.javasharks.escapethespecs.exception.InvalidOptionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OptionLetterTest {

    @ParameterizedTest(name = "\"{0}\" → {1}")
    @CsvSource(delimiter = '|', value = {"A|A", "b|B", "' c '|C", "'  d'|D"})
    @DisplayName("SPEC-012.4: la opción se interpreta sin distinguir mayúsculas e ignorando espacios (CLR-011)")
    void parsesCaseInsensitiveAndTrimmed(String raw, OptionLetter expected) {
        assertThat(OptionLetter.parse(raw)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "\"{0}\" se rechaza")
    @ValueSource(strings = {"E", "AB", "1", "a)", "Á", "opción A", "   "})
    @NullAndEmptySource
    @DisplayName("SPEC-012.1: una opción distinta de A, B, C o D se rechaza como opción inválida (CLR-001)")
    void rejectsAnythingElse(String raw) {
        assertThatThrownBy(() -> OptionLetter.parse(raw)).isInstanceOf(InvalidOptionException.class);
    }

    @Test
    @DisplayName("SPEC-012.1: el error de opción inválida indica cuáles son las opciones válidas")
    void invalidOptionMessageListsValidOptions() {
        assertThatThrownBy(() -> OptionLetter.parse("E"))
                .hasMessageContaining("A, B, C o D")
                .isInstanceOfSatisfying(InvalidOptionException.class,
                        e -> assertThat(e.getRawValue()).isEqualTo("E"));
    }
}
