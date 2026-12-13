package com.fiap.biblioteca.emprestimo.dto;

import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;

import java.time.LocalDate;
import java.util.UUID;

public record EmprestimoFiltroRequest(
        UUID usuarioId,
        UUID exemplarId,
        EmprestimoStatus status,
        LocalDate dataEmprestimoInicio,
        LocalDate dataEmprestimoFim,
        Boolean somenteAtrasados
) {
}
