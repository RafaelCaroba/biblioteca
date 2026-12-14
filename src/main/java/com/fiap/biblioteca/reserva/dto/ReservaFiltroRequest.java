package com.fiap.biblioteca.reserva.dto;

import com.fiap.biblioteca.reserva.entity.ReservaStatus;

import java.util.UUID;

public record ReservaFiltroRequest(
        UUID usuarioId,
        UUID livroId,
        ReservaStatus status
) {
}
