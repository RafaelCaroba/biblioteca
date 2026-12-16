package com.fiap.biblioteca.exemplar.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateExemplarRequest(
        @Schema(description = "ID de um livro já cadastrado.", example = "123e4567-e89b-12d3-a456-426614174000")
        @NotNull(message = "O livro é obrigatório.")
        UUID livroId,
        @Schema(description = "Identificador físico único.", example = "TOMBO-001")
        @NotBlank(message = "O código de tombo é obrigatório.")
        @Size(max = 60, message = "O código de tombo deve ter no máximo 60 caracteres.")
        String codigoTombo
) {
}
