package com.fiap.biblioteca.exemplar.dto;

import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;

import java.time.Instant;
import java.util.UUID;

public record ExemplarResponse(
        UUID id,
        UUID livroId,
        ExemplarStatus status,
        String codigoTombo,
        Instant createdAt,
        Instant lastUpdatedAt
) {
    public static ExemplarResponse fromEntity(Exemplar exemplar) {
        return new ExemplarResponse(exemplar.getId(), exemplar.getLivro().getId(), exemplar.getStatus(),
                exemplar.getCodigoTombo(), exemplar.getCreatedAt(), exemplar.getLastUpdatedAt());
    }
}
