package com.fiap.biblioteca.reserva.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateReservaRequest(
        @NotNull(message = "Id do usuário não pode estar vazio.")
        UUID usuarioId,

        @NotNull(message = "Id do livro não pode estar vazio.")
        UUID livroId
) {
}
