package com.fiap.biblioteca.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUsuarioRequest(
        @Schema(example = "Ana Silva")
        @NotBlank(message = "O campo nome não pode estar nulo ou vazio.")
        @Size(max = 255, message = "O campo nome é muito grande.")
        String nome,

        @Schema(example = "ana@example.com")
        @NotBlank(message = "O campo email não pode estar nulo ou vazio.")
        @Email(message = "O campo email deve ser válido.")
        @Size(max = 255, message = "O campo email é muito grande.")
        String email
) {
}
