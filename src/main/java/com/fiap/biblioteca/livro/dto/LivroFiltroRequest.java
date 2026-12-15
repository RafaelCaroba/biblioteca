package com.fiap.biblioteca.livro.dto;

public record LivroFiltroRequest(
        String titulo,
        String autor,
        String isbn,
        Boolean disponivel
) {
}
