package com.fiap.biblioteca.exemplar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateExemplarRequest(
        @NotNull(message = "O livro é obrigatório.")
        UUID livroId,
        @NotBlank(message = "O código de tombo é obrigatório.")
        @Size(max = 60, message = "O código de tombo deve ter no máximo 60 caracteres.")
        String codigoTombo
) {
}
