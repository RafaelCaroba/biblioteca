package com.fiap.biblioteca.emprestimo.exception;

import java.util.UUID;

public class EmprestimoNaoEncontradoException extends RuntimeException {
    public EmprestimoNaoEncontradoException(UUID emprestimoId) {
        super("Empréstimo não encontrado para o id: " + emprestimoId);
    }
}
