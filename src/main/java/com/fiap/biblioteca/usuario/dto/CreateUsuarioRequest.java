package com.fiap.biblioteca.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUsuarioRequest(
        @NotBlank(message = "O campo nome não pode estar nulo ou vazio.")
        @Size(max = 255, message = "O campo nome é muito grande.")
        String nome,

        @NotBlank(message = "O campo email não pode estar nulo ou vazio.")
        @Email(message = "O campo email deve ser válido.")
        @Size(max = 255, message = "O campo email é muito grande.")
        String email
) {
}
