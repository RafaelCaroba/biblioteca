package com.fiap.biblioteca.emprestimo.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateEmprestimoRequest(

        @NotNull(message = "Id do usuário não pode estar vazio.")
        UUID usuarioId,

        @NotNull(message = "Id do livro não pode estar vazio.")
        UUID livroId

) {
}
