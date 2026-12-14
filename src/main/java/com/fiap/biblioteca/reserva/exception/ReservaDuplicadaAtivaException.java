package com.fiap.biblioteca.reserva.exception;

import java.util.UUID;

public class ReservaDuplicadaAtivaException extends RuntimeException {

    public ReservaDuplicadaAtivaException(UUID usuarioId, UUID livroId) {
        super("Usuário já possui reserva ativa para este livro. usuarioId=" + usuarioId + ", livroId=" + livroId);
    }
}
