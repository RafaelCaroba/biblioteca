package com.fiap.biblioteca.exemplar.dto;

import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateExemplarRequest(
        @Schema(description = "ID do novo livro, se a troca for permitida.", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID livroId,
        @Schema(example = "TOMBO-002")
        @Pattern(regexp = ".*\\S.*", message = "O código de tombo não pode estar vazio.")
        @Size(max = 60, message = "O código de tombo deve ter no máximo 60 caracteres.")
        String codigoTombo,
        @Schema(description = "Controlado pelos fluxos de negócio; só pode ser omitido ou manter o valor atual.")
        ExemplarStatus status
) {
}
