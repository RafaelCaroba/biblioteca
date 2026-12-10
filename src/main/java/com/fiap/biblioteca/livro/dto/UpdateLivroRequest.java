package com.fiap.biblioteca.livro.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.ISBN;

public record UpdateLivroRequest(
        @Size(max = 255, message = "O campo titulo é muito grande")
        String titulo,

        @Size(max = 255, message = "O campo autor é muito grande")
        String autor,

        @Size(min = 13, max = 13, message = "O código ISBN deve ter 13 dígitos.")
        @Pattern(regexp = "\\d+", message = "Envie apenas os números do ISBN")
        @ISBN(type = ISBN.Type.ISBN_13, message = "ISBN-13 inválido.")
        String isbn
) {
}
