package com.fiap.biblioteca.relatorio.repository;

import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface RelatorioRepository extends Repository<Emprestimo, UUID> {

    @Query("""
            select l.id as livroId,
                   l.titulo as titulo,
                   l.autor as autor,
                   count(e.id) as totalEmprestimos
            from Emprestimo e, Exemplar x join x.livro l
            where e.exemplarId = x.id
            group by l.id, l.titulo, l.autor
            order by count(e.id) desc, l.titulo asc, l.id asc
            """)
    List<LivroMaisEmprestadoProjection> buscarTop20LivrosMaisEmprestados(Pageable pageable);
}
