package com.fiap.biblioteca.emprestimo.dto;

import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EmprestimoResponse(

        UUID id,
        UUID usuarioId,
        UUID exemplarId,
        UUID livroId,
        String titulo,
        String autor,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucaoEfetiva,
        EmprestimoStatus status,
        Instant createdAt,
        Instant lastUpdatedAt

) {

    public static EmprestimoResponse fromEntity(Emprestimo emprestimo, UUID livroId, String titulo, String autor) {
        return new EmprestimoResponse(
                emprestimo.getId(),
                emprestimo.getUsuarioId(),
                emprestimo.getExemplarId(),
                livroId,
                titulo,
                autor,
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucaoEfetiva(),
                emprestimo.getStatus(),
                emprestimo.getCreatedAt(),
                emprestimo.getLastUpdatedAt()
        );
    }

}
