package com.fiap.biblioteca.emprestimo.repository;

import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EmprestimoRepository extends JpaRepository<Emprestimo, UUID>, JpaSpecificationExecutor<Emprestimo> {

    boolean existsByUsuarioIdAndStatus(UUID usuarioId, EmprestimoStatus status);

    boolean existsByExemplarIdAndStatus(UUID exemplarId, EmprestimoStatus status);
}
