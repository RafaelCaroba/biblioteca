package com.fiap.biblioteca.reserva.service;

import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.exception.UsuarioComEmprestimoAtivoException;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.exception.LivroNaoEncontradoException;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import com.fiap.biblioteca.reserva.dto.CreateReservaRequest;
import com.fiap.biblioteca.reserva.dto.ReservaFiltroRequest;
import com.fiap.biblioteca.reserva.dto.ReservaResponse;
import com.fiap.biblioteca.reserva.entity.Reserva;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import com.fiap.biblioteca.reserva.exception.ReservaDuplicadaAtivaException;
import com.fiap.biblioteca.reserva.exception.ReservaNaoCancelavelException;
import com.fiap.biblioteca.reserva.exception.ReservaNaoEncontradaException;
import com.fiap.biblioteca.reserva.exception.ReservaNaoPermitidaException;
import com.fiap.biblioteca.reserva.repository.ReservaRepository;
import com.fiap.biblioteca.reserva.repository.ReservaSpecifications;
import com.fiap.biblioteca.usuario.exception.UsuarioNaoEncontradoException;
import com.fiap.biblioteca.usuario.repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
public class ReservaService {
    private static final Set<ReservaStatus> STATUS_RESERVA_ATIVA =
            Set.of(ReservaStatus.PENDENTE, ReservaStatus.DISPONIBILIZADA);

    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final ExemplarRepository exemplarRepository;

    public ReservaService(ReservaRepository reservaRepository, UsuarioRepository usuarioRepository, LivroRepository livroRepository, EmprestimoRepository emprestimoRepository, ExemplarRepository exemplarRepository) {
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.exemplarRepository = exemplarRepository;
    }

    @Transactional
    public ReservaResponse criarReserva(CreateReservaRequest createReservaRequest) {

        validarReservaRequest(createReservaRequest);
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));

        Reserva reserva = new Reserva();
        reserva.setUsuarioId(createReservaRequest.usuarioId());
        reserva.setLivroId(createReservaRequest.livroId());
        reserva.setDataReserva(hoje);
        reserva.setStatus(ReservaStatus.PENDENTE);

        return ReservaResponse.fromEntity(reservaRepository.saveAndFlush(reserva));
    }

    @Transactional(readOnly = true)
    public ReservaResponse buscarReservaPorId(UUID reservaId) {
        return reservaRepository.findById(reservaId)
                .map(ReservaResponse::fromEntity)
                .orElseThrow(() -> new ReservaNaoEncontradaException(reservaId));
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> buscarReservas(ReservaFiltroRequest filtro) {
        return reservaRepository.findAll(ReservaSpecifications.comFiltro(filtro))
                .stream()
                .map(ReservaResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ReservaResponse cancelarReserva(UUID reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new ReservaNaoEncontradaException(reservaId));

        if (reserva.getStatus() != ReservaStatus.PENDENTE && reserva.getStatus() != ReservaStatus.DISPONIBILIZADA) {
            throw new ReservaNaoCancelavelException(reservaId);
        }

        UUID exemplarId = reserva.getExemplarId();
        reserva.setStatus(ReservaStatus.CANCELADA);
        reserva.setDataExpiracao(null);
        reservaRepository.saveAndFlush(reserva);

        if (exemplarId != null) {
            if (!disponibilizarExemplarParaProximaReserva(reserva.getLivroId(), exemplarId)) {
                Exemplar exemplar = exemplarRepository.findById(exemplarId)
                        .orElseThrow(() -> new ReservaNaoPermitidaException("Exemplar associado à reserva não foi encontrado."));
                exemplar.setStatus(ExemplarStatus.DISPONIVEL);
                exemplarRepository.saveAndFlush(exemplar);
            }
        }

        return ReservaResponse.fromEntity(reserva);
    }

    @Transactional
    public boolean disponibilizarExemplarParaProximaReserva(UUID livroId, UUID exemplarId) {
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        Reserva reserva = reservaRepository.findFirstByLivroIdAndStatusOrderByDataReservaAscCreatedAtAsc(
                livroId, ReservaStatus.PENDENTE
        ).orElse(null);

        if (reserva == null) {
            return false;
        }

        Exemplar exemplar = exemplarRepository.findById(exemplarId)
                .orElseThrow(() -> new ReservaNaoPermitidaException("Exemplar informado para disponibilização não foi encontrado."));
        if (exemplar.getLivro() == null || !livroId.equals(exemplar.getLivro().getId())) {
            throw new ReservaNaoPermitidaException("Exemplar informado não pertence ao livro da fila de reserva.");
        }

        reserva.setStatus(ReservaStatus.DISPONIBILIZADA);
        reserva.setExemplarId(exemplarId);
        reserva.setDataExpiracao(hoje.plusDays(3));
        exemplar.setStatus(ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA);
        exemplarRepository.saveAndFlush(exemplar);
        reservaRepository.saveAndFlush(reserva);
        return true;
    }

    private void validarReservaRequest(CreateReservaRequest createReservaRequest) {

        if (!usuarioRepository.existsById(createReservaRequest.usuarioId())) {
            throw new UsuarioNaoEncontradoException(createReservaRequest.usuarioId());
        }

        if (!livroRepository.existsById(createReservaRequest.livroId())) {
            throw new LivroNaoEncontradoException(createReservaRequest.livroId());
        }

        if (emprestimoRepository.existsByUsuarioIdAndStatus(
                createReservaRequest.usuarioId(), EmprestimoStatus.ATIVO)) {
            throw new UsuarioComEmprestimoAtivoException(createReservaRequest.usuarioId());
        }

        if (exemplarRepository.existsByLivroIdAndStatus(
                createReservaRequest.livroId(), ExemplarStatus.DISPONIVEL)) {
            throw new ReservaNaoPermitidaException("Reserva não permitida: " +
                    "existe um exemplar disponível pra esse livro.");
        }

        if (reservaRepository.existsByUsuarioIdAndLivroIdAndStatusIn(
                createReservaRequest.usuarioId(),
                createReservaRequest.livroId(),
                STATUS_RESERVA_ATIVA)) {
            throw new ReservaDuplicadaAtivaException(
                    createReservaRequest.usuarioId(),
                    createReservaRequest.livroId()
            );
        }

    }

}
