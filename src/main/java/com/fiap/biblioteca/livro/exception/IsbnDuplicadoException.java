package com.fiap.biblioteca.livro.exception;

public class IsbnDuplicadoException extends RuntimeException {

    public IsbnDuplicadoException(String isbn) {
        super("O ISBN informado já está cadastrado: " + isbn);
    }
}
