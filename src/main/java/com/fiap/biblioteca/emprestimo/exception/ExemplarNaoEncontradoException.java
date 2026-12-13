package com.fiap.biblioteca.emprestimo.exception;

import java.util.UUID;

public class ExemplarNaoEncontradoException extends RuntimeException {

    public ExemplarNaoEncontradoException(UUID exemplarId) {
        super("Exemplar não encontrado para o id: " + exemplarId);
    }
}
