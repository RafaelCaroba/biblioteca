package com.fiap.biblioteca.relatorio.repository;

import java.util.UUID;

public interface LivroMaisEmprestadoProjection {
    UUID getLivroId();

    String getTitulo();

    String getAutor();

    Long getTotalEmprestimos();
}
