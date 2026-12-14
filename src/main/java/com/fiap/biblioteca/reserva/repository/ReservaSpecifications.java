package com.fiap.biblioteca.reserva.repository;

import com.fiap.biblioteca.reserva.dto.ReservaFiltroRequest;
import com.fiap.biblioteca.reserva.entity.Reserva;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ReservaSpecifications {

    private ReservaSpecifications() {
    }

    public static Specification<Reserva> comFiltro(ReservaFiltroRequest filtro) {
        return (root, query, criteriaBuilder) -> {
            if (filtro == null) {
                return criteriaBuilder.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filtro.usuarioId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("usuarioId"), filtro.usuarioId()));
            }

            if (filtro.livroId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("livroId"), filtro.livroId()));
            }

            if (filtro.status() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), filtro.status()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
