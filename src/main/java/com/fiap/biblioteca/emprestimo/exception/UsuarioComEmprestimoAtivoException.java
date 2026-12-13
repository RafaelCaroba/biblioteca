package com.fiap.biblioteca.emprestimo.exception;

import java.util.UUID;

public class UsuarioComEmprestimoAtivoException extends RuntimeException {

    public UsuarioComEmprestimoAtivoException(UUID usuarioId) {
        super("O usuário já possui empréstimo ativo: " + usuarioId);
    }
}
