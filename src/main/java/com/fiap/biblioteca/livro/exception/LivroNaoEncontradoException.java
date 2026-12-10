package com.fiap.biblioteca.livro.exception;

import java.util.UUID;

public class LivroNaoEncontradoException extends RuntimeException {

    public LivroNaoEncontradoException(UUID id) {
        super("Livro não encontrado para o id: " + id);
    }
}
