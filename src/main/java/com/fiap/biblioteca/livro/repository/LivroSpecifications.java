package com.fiap.biblioteca.livro.repository;

import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.livro.dto.LivroFiltroRequest;
import com.fiap.biblioteca.livro.entity.Livro;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class LivroSpecifications {

    private LivroSpecifications() {
    }

    public static Specification<Livro> comFiltro(LivroFiltroRequest filtro) {
        return (root, query, criteriaBuilder) -> {
            if (filtro == null) {
                return criteriaBuilder.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();
            adicionarBuscaParcial(predicates, root, criteriaBuilder, "titulo", filtro.titulo());
            adicionarBuscaParcial(predicates, root, criteriaBuilder, "autor", filtro.autor());

            if (filtro.isbn() != null && !filtro.isbn().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("isbn"), filtro.isbn().trim()));
            }

            if (filtro.disponivel() != null) {
                Subquery<Integer> exemplarDisponivel = query.subquery(Integer.class);
                Root<Exemplar> exemplar = exemplarDisponivel.from(Exemplar.class);
                exemplarDisponivel.select(criteriaBuilder.literal(1));
                exemplarDisponivel.where(
                        criteriaBuilder.equal(exemplar.get("livro").get("id"), root.get("id")),
                        criteriaBuilder.equal(exemplar.get("status"), ExemplarStatus.DISPONIVEL)
                );
                Predicate existeExemplarDisponivel = criteriaBuilder.exists(exemplarDisponivel);
                predicates.add(filtro.disponivel()
                        ? existeExemplarDisponivel
                        : criteriaBuilder.not(existeExemplarDisponivel));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void adicionarBuscaParcial(
            List<Predicate> predicates,
            Root<Livro> root,
            jakarta.persistence.criteria.CriteriaBuilder criteriaBuilder,
            String campo,
            String valor
    ) {
        if (valor == null || valor.isBlank()) {
            return;
        }

        String termo = escaparLike(valor.trim().toLowerCase(Locale.ROOT));
        predicates.add(criteriaBuilder.like(
                criteriaBuilder.lower(root.<String>get(campo)),
                "%" + termo + "%",
                '\\'
        ));
    }

    private static String escaparLike(String valor) {
        return valor.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
