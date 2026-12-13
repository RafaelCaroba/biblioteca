package com.fiap.biblioteca.emprestimo.exception;

import java.util.UUID;

public class ExemplarIndisponivelException extends RuntimeException {

    public ExemplarIndisponivelException(UUID livroId) {
        super("Não há exemplar disponível para o livro: " + livroId);
    }
}
