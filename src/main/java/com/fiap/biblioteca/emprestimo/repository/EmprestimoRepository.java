package com.fiap.biblioteca.emprestimo.repository;

import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface EmprestimoRepository extends JpaRepository<Emprestimo, UUID>, JpaSpecificationExecutor<Emprestimo> {

    boolean existsByUsuarioIdAndStatus(UUID usuarioId, EmprestimoStatus status);

    @Query("""
            select case when count(e) > 0 then true else false end
            from Emprestimo e
            where e.usuarioId = :usuarioId
              and e.status = :status
              and e.exemplarId in (
                  select x.id from Exemplar x where x.livro.id = :livroId
              )
            """)
    boolean existsByUsuarioIdAndLivroIdAndStatus(
            @Param("usuarioId") UUID usuarioId,
            @Param("livroId") UUID livroId,
            @Param("status") EmprestimoStatus status
    );

    boolean existsByExemplarIdAndStatus(UUID exemplarId, EmprestimoStatus status);

    boolean existsByExemplarId(UUID exemplarId);

    @Query("""
            select e.id as emprestimoId,
                   l.id as livroId,
                   l.titulo as titulo,
                   l.autor as autor
            from Emprestimo e, Exemplar x join x.livro l
            where e.exemplarId = x.id
              and e.id in :emprestimoIds
            """)
    List<EmprestimoLivroProjection> buscarDadosDosLivrosPorEmprestimoIds(
            @Param("emprestimoIds") Collection<UUID> emprestimoIds
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Emprestimo e where e.id = :id")
    Optional<Emprestimo> findByIdForUpdate(@Param("id") UUID id);
}
