package com.fiap.biblioteca.exemplar.exception;

public class CodigoTomboDuplicadoException extends RuntimeException {
    public CodigoTomboDuplicadoException(String codigoTombo) {
        super("O código de tombo já está cadastrado: " + codigoTombo);
    }
}
