package com.fiap.biblioteca.reserva.repository;

import com.fiap.biblioteca.reserva.entity.Reserva;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, UUID>, JpaSpecificationExecutor<Reserva> {

    boolean existsByUsuarioIdAndLivroIdAndStatusIn(UUID usuarioId, UUID livroId, Collection<ReservaStatus> status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Reserva> findFirstByLivroIdAndStatusOrderByDataReservaAscCreatedAtAsc(UUID livroId, ReservaStatus status);

    List<Reserva> findByUsuarioIdAndStatusInOrderByDataReservaAsc(UUID usuarioId, Collection<ReservaStatus> status);
}
