package com.fiap.biblioteca.emprestimo.repository;

import java.util.UUID;

public interface EmprestimoLivroProjection {
    UUID getEmprestimoId();

    UUID getLivroId();

    String getTitulo();

    String getAutor();
}
