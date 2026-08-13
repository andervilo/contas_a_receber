package com.example.demo.domain.model;

public enum TipoPessoa {
    PF(11),
    PJ(14);

    private final int tamanhoDocumento;

    TipoPessoa(int tamanhoDocumento) {
        this.tamanhoDocumento = tamanhoDocumento;
    }

    public int tamanhoDocumento() {
        return tamanhoDocumento;
    }
}
