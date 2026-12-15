package com.fiap.biblioteca.exemplar.dto;

import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateExemplarRequest(
        UUID livroId,
        @Pattern(regexp = ".*\\S.*", message = "O código de tombo não pode estar vazio.")
        @Size(max = 60, message = "O código de tombo deve ter no máximo 60 caracteres.")
        String codigoTombo,
        ExemplarStatus status
) {
}
