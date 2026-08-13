package com.example.demo.domain.model;

import com.example.demo.domain.exception.InvalidDocumentException;

/**
 * Value object que representa o documento (CPF/CNPJ) de um cliente.
 * O valor é sempre armazenado apenas com dígitos.
 */
public record Document(String value) {

    /**
     * Valida e normaliza um documento de acordo com o {@link TipoPessoa}.
     */
    public static Document of(TipoPessoa tipoPessoa, String raw) {
        if (tipoPessoa == null) {
            throw new InvalidDocumentException("tipoPessoa é obrigatório para validar o documento");
        }
        String digits = raw == null ? "" : raw.replaceAll("\\D", "");
        if (digits.length() != tipoPessoa.tamanhoDocumento()) {
            throw new InvalidDocumentException(
                    "documento deve conter " + tipoPessoa.tamanhoDocumento() + " dígitos para " + tipoPessoa);
        }
        boolean valido = switch (tipoPessoa) {
            case PF -> isValidCpf(digits);
            case PJ -> isValidCnpj(digits);
        };
        if (!valido) {
            throw new InvalidDocumentException("documento inválido para " + tipoPessoa);
        }
        return new Document(digits);
    }

    private static boolean isValidCpf(String cpf) {
        if (cpf.chars().distinct().count() == 1) {
            return false;
        }
        int firstCheck = checkDigit(cpf, 9, 10);
        int secondCheck = checkDigit(cpf, 10, 11);
        return firstCheck == (cpf.charAt(9) - '0') && secondCheck == (cpf.charAt(10) - '0');
    }

    private static int checkDigit(String cpf, int length, int startWeight) {
        int sum = 0;
        int weight = startWeight;
        for (int i = 0; i < length; i++) {
            sum += (cpf.charAt(i) - '0') * weight--;
        }
        int result = 11 - (sum % 11);
        return result >= 10 ? 0 : result;
    }

    private static boolean isValidCnpj(String cnpj) {
        if (cnpj.chars().distinct().count() == 1) {
            return false;
        }
        int[] firstWeights = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] secondWeights = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int firstCheck = cnpjCheckDigit(cnpj, firstWeights);
        int secondCheck = cnpjCheckDigit(cnpj, secondWeights);
        return firstCheck == (cnpj.charAt(12) - '0') && secondCheck == (cnpj.charAt(13) - '0');
    }

    private static int cnpjCheckDigit(String cnpj, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += (cnpj.charAt(i) - '0') * weights[i];
        }
        int result = sum % 11;
        return result < 2 ? 0 : 11 - result;
    }
}
