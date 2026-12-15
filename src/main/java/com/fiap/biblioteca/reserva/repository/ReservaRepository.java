package com.fiap.biblioteca.reserva.repository;

import com.fiap.biblioteca.reserva.entity.Reserva;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, UUID>, JpaSpecificationExecutor<Reserva> {

    boolean existsByUsuarioIdAndLivroIdAndStatusIn(UUID usuarioId, UUID livroId, Collection<ReservaStatus> status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Reserva> findFirstByLivroIdAndStatusOrderByDataReservaAscCreatedAtAsc(UUID livroId, ReservaStatus status);

    Page<Reserva> findByUsuarioIdAndStatusIn(UUID usuarioId, Collection<ReservaStatus> status, Pageable pageable);

    boolean existsByExemplarIdAndStatusIn(UUID exemplarId, Collection<ReservaStatus> status);

    boolean existsByExemplarId(UUID exemplarId);

    boolean existsByLivroIdAndStatus(UUID livroId, ReservaStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Reserva> findByStatusAndDataExpiracaoBeforeOrderByDataExpiracaoAscCreatedAtAsc(
            ReservaStatus status, LocalDate dataExpiracao
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reserva r where r.id = :id")
    Optional<Reserva> findByIdForUpdate(@Param("id") UUID id);
}
