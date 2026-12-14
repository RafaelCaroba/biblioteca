package com.fiap.biblioteca.reserva.exception;

import java.util.UUID;

public class ReservaNaoCancelavelException extends RuntimeException {

    public ReservaNaoCancelavelException(UUID reservaId) {
        super("Reserva não pode ser cancelada no estado atual. id=" + reservaId);
    }
}
