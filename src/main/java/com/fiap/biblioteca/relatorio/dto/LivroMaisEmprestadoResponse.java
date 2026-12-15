package com.fiap.biblioteca.relatorio.dto;

import java.util.UUID;

public record LivroMaisEmprestadoResponse(
        int posicao,
        UUID livroId,
        String titulo,
        String autor,
        long totalEmprestimos
) {
}
