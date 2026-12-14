package com.fiap.biblioteca.usuario.dto;

import com.fiap.biblioteca.usuario.entity.Usuario;

import java.time.Instant;
import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String nome,
        String email,
        Instant createdAt,
        Instant lastUpdatedAt
) {

    public static UsuarioResponse fromEntity(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getCreatedAt(),
                usuario.getLastUpdatedAt()
        );
    }
}
