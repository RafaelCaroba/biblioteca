package com.fiap.biblioteca.usuario.exception;

public class EmailDuplicadoException extends RuntimeException {

    public EmailDuplicadoException(String email) {
        super("O email informado já está cadastrado: " + email);
    }
}
