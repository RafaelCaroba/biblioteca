package com.fiap.biblioteca.emprestimo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateEmprestimoRequest(

        @Schema(description = "ID de usuário cadastrado.", example = "123e4567-e89b-12d3-a456-426614174000")
        @NotNull(message = "Id do usuário não pode estar vazio.")
        UUID usuarioId,

        @Schema(description = "ID do livro a emprestar.", example = "123e4567-e89b-12d3-a456-426614174001")
        @NotNull(message = "Id do livro não pode estar vazio.")
        UUID livroId

) {
}
