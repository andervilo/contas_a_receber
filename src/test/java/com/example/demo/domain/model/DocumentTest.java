package com.example.demo.domain.model;

import com.example.demo.domain.exception.InvalidDocumentException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentTest {

    @Test
    void shouldNormalizeAndAcceptValidCpf() {
        Document document = Document.of(TipoPessoa.PF, "390.533.447-05");

        assertThat(document.value()).isEqualTo("39053344705");
    }

    @Test
    void shouldAcceptValidCnpj() {
        Document document = Document.of(TipoPessoa.PJ, "11.222.333/0001-81");

        assertThat(document.value()).isEqualTo("11222333000181");
    }

    @Test
    void shouldRejectCpfWithInvalidCheckDigit() {
        assertThatThrownBy(() -> Document.of(TipoPessoa.PF, "39053344700"))
                .isInstanceOf(InvalidDocumentException.class);
    }

    @Test
    void shouldRejectCnpjWithInvalidCheckDigit() {
        assertThatThrownBy(() -> Document.of(TipoPessoa.PJ, "11222333000100"))
                .isInstanceOf(InvalidDocumentException.class);
    }

    @Test
    void shouldRejectDocumentWithWrongLengthForType() {
        assertThatThrownBy(() -> Document.of(TipoPessoa.PF, "11222333000181"))
                .isInstanceOf(InvalidDocumentException.class);
    }

    @Test
    void shouldRejectRepeatedDigits() {
        assertThatThrownBy(() -> Document.of(TipoPessoa.PF, "11111111111"))
                .isInstanceOf(InvalidDocumentException.class);
    }
}
