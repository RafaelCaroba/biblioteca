package com.fiap.biblioteca.exemplar.repository;

import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExemplarRepository extends JpaRepository<Exemplar, UUID>, JpaSpecificationExecutor<Exemplar> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Exemplar> findFirstByLivroIdAndStatusOrderByCreatedAtAsc(UUID livroId, ExemplarStatus status);

    boolean existsByLivroIdAndStatus(UUID livroId, ExemplarStatus status);
}
