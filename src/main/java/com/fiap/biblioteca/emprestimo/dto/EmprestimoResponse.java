package com.fiap.biblioteca.emprestimo.dto;

import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EmprestimoResponse(

        UUID usuarioId,
        UUID exemplarId,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucaoEfetiva,
        EmprestimoStatus status,
        Instant createdAt,
        Instant lastUpdatedAt

) {

    public static EmprestimoResponse fromEntity(Emprestimo emprestimo) {
        return new EmprestimoResponse(
                emprestimo.getUsuarioId(),
                emprestimo.getExemplarId(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucaoEfetiva(),
                emprestimo.getStatus(),
                emprestimo.getCreatedAt(),
                emprestimo.getLastUpdatedAt()
        );
    }

}
