package com.fiap.biblioteca.reserva.dto;

import com.fiap.biblioteca.reserva.entity.Reserva;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ReservaResponse(
        UUID id,
        UUID usuarioId,
        UUID livroId,
        UUID exemplarId,
        LocalDate dataReserva,
        LocalDate dataExpiracao,
        ReservaStatus status,
        Long posicaoFila,
        Instant createdAt,
        Instant lastUpdatedAt
) {

    public static ReservaResponse fromEntity(Reserva reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getUsuarioId(),
                reserva.getLivroId(),
                reserva.getExemplarId(),
                reserva.getDataReserva(),
                reserva.getDataExpiracao(),
                reserva.getStatus(),
                reserva.getPosicaoFila(),
                reserva.getCreatedAt(),
                reserva.getLastUpdatedAt()
        );
    }
}
