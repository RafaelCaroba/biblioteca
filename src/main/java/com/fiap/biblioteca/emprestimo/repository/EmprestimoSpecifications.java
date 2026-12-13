package com.fiap.biblioteca.emprestimo.repository;

import com.fiap.biblioteca.emprestimo.dto.EmprestimoFiltroRequest;
import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public final class EmprestimoSpecifications {

    private EmprestimoSpecifications() {
    }

    public static Specification<Emprestimo> comFiltro(EmprestimoFiltroRequest filtro) {
        return (root, query, criteriaBuilder) -> {
            if (filtro == null) {
                return criteriaBuilder.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filtro.usuarioId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("usuarioId"), filtro.usuarioId()));
            }

            if (filtro.exemplarId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("exemplarId"), filtro.exemplarId()));
            }

            if (filtro.status() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), filtro.status()));
            }

            if (filtro.dataEmprestimoInicio() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("dataEmprestimo"),
                        filtro.dataEmprestimoInicio()
                ));
            }

            if (filtro.dataEmprestimoFim() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("dataEmprestimo"),
                        filtro.dataEmprestimoFim()
                ));
            }

            if (Boolean.TRUE.equals(filtro.somenteAtrasados())) {
                LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
                predicates.add(criteriaBuilder.equal(root.get("status"), EmprestimoStatus.ATIVO));
                predicates.add(criteriaBuilder.lessThan(root.get("dataPrevistaDevolucao"), hoje));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
