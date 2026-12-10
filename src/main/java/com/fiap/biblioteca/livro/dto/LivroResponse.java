package com.fiap.biblioteca.livro.dto;

import com.fiap.biblioteca.livro.entity.Livro;

import java.time.Instant;
import java.util.UUID;

public record LivroResponse(
        UUID id,
        String titulo,
        String autor,
        String isbn,
        Instant createdAt,
        Instant lastUpdatedAt
) {

    public static LivroResponse fromEntity(Livro livro) {
        return new LivroResponse(
                livro.getId(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getIsbn(),
                livro.getCreatedAt(),
                livro.getLastUpdatedAt()
        );
    }
}
