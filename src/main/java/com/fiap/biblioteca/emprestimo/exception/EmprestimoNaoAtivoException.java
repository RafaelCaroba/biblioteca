package com.fiap.biblioteca.emprestimo.exception;

import java.util.UUID;

public class EmprestimoNaoAtivoException extends RuntimeException {

    public EmprestimoNaoAtivoException(UUID emprestimoId) {
        super("Empréstimo não está ativo e não pode ser devolvido. Id: " + emprestimoId);
    }
}
