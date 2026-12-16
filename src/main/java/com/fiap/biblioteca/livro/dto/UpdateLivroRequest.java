package com.fiap.biblioteca.livro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.ISBN;

public record UpdateLivroRequest(
        @Schema(example = "Domain-Driven Design")
        @Size(max = 255, message = "O campo titulo é muito grande")
        String titulo,

        @Schema(example = "Eric Evans")
        @Size(max = 255, message = "O campo autor é muito grande")
        String autor,

        @Schema(description = "ISBN-13 válido, sem separadores.", example = "9780321125217")
        @Size(min = 13, max = 13, message = "O código ISBN deve ter 13 dígitos.")
        @Pattern(regexp = "\\d+", message = "Envie apenas os números do ISBN")
        @ISBN(type = ISBN.Type.ISBN_13, message = "ISBN-13 inválido.")
        String isbn
) {
}
