package com.fiap.biblioteca.reserva.service;

import com.fiap.biblioteca.emprestimo.dto.EmprestimoResponse;
import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.exception.UsuarioComEmprestimoAtivoException;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.emprestimo.service.EmprestimoResponseMapper;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    private final EmprestimoResponseMapper emprestimoResponseMapper;

    public ReservaService(ReservaRepository reservaRepository, UsuarioRepository usuarioRepository, LivroRepository livroRepository, EmprestimoRepository emprestimoRepository, ExemplarRepository exemplarRepository, EmprestimoResponseMapper emprestimoResponseMapper) {
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.exemplarRepository = exemplarRepository;
        this.emprestimoResponseMapper = emprestimoResponseMapper;
    }

    @Transactional
    public ReservaResponse criarReserva(CreateReservaRequest createReservaRequest) {

        travarLivro(createReservaRequest.livroId());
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

    @Transactional
    public EmprestimoResponse confirmarRetirada(UUID reservaId) {
        Reserva reserva = reservaRepository.findByIdForUpdate(reservaId)
                .orElseThrow(() -> new ReservaNaoEncontradaException(reservaId));
        if (reserva.getStatus() != ReservaStatus.DISPONIBILIZADA) {
            throw new ReservaNaoPermitidaException("A reserva não está disponibilizada para retirada.");
        }

        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        if (reserva.getDataExpiracao() == null || hoje.isAfter(reserva.getDataExpiracao())) {
            throw new ReservaNaoPermitidaException("O prazo de retirada da reserva expirou.");
        }

        UUID exemplarId = reserva.getExemplarId();
        if (exemplarId == null) {
            throw new ReservaNaoPermitidaException("A reserva disponibilizada não possui exemplar associado.");
        }

        Exemplar exemplar = exemplarRepository.findByIdForUpdate(exemplarId)
                .orElseThrow(() -> new ReservaNaoPermitidaException("Exemplar associado à reserva não foi encontrado."));
        if (exemplar.getLivro() == null || !reserva.getLivroId().equals(exemplar.getLivro().getId())
                || exemplar.getStatus() != ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA
                || emprestimoRepository.existsByExemplarIdAndStatus(exemplarId, EmprestimoStatus.ATIVO)) {
            throw new ReservaNaoPermitidaException("O exemplar associado não está disponível para retirada desta reserva.");
        }

        if (!usuarioRepository.existsById(reserva.getUsuarioId())) {
            throw new UsuarioNaoEncontradoException(reserva.getUsuarioId());
        }
        if (emprestimoRepository.existsByUsuarioIdAndStatus(reserva.getUsuarioId(), EmprestimoStatus.ATIVO)) {
            throw new UsuarioComEmprestimoAtivoException(reserva.getUsuarioId());
        }

        Emprestimo emprestimo = new Emprestimo(
                reserva.getUsuarioId(),
                exemplarId,
                hoje,
                hoje.plusDays(14),
                EmprestimoStatus.ATIVO
        );
        exemplar.setStatus(ExemplarStatus.EMPRESTADO);
        reserva.setStatus(ReservaStatus.CONCLUIDA);
        reserva.setDataExpiracao(null);

        Emprestimo salvo = emprestimoRepository.saveAndFlush(emprestimo);
        exemplarRepository.saveAndFlush(exemplar);
        reservaRepository.saveAndFlush(reserva);
        log.info("Retirada de reserva confirmada. reservaId={} emprestimoId={}", reservaId, salvo.getId());
        return emprestimoResponseMapper.toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public Page<ReservaResponse> buscarReservas(ReservaFiltroRequest filtro, Pageable pageable) {
        return reservaRepository.findAll(ReservaSpecifications.comFiltro(filtro), pageable)
                .map(ReservaResponse::fromEntity);
    }

    @Transactional
    public ReservaResponse cancelarReserva(UUID reservaId) {
        Reserva reserva = reservaRepository.findByIdForUpdate(reservaId)
                .orElseThrow(() -> new ReservaNaoEncontradaException(reservaId));

        if (reserva.getStatus() != ReservaStatus.PENDENTE && reserva.getStatus() != ReservaStatus.DISPONIBILIZADA) {
            throw new ReservaNaoCancelavelException(reservaId);
        }

        UUID exemplarId = reserva.getStatus() == ReservaStatus.DISPONIBILIZADA ? reserva.getExemplarId() : null;
        Exemplar exemplar = exemplarId == null ? null : exemplarRepository.findByIdForUpdate(exemplarId)
                .orElseThrow(() -> new ReservaNaoPermitidaException("Exemplar associado à reserva não foi encontrado."));
        reserva.setStatus(ReservaStatus.CANCELADA);
        reserva.setDataExpiracao(null);
        reservaRepository.saveAndFlush(reserva);

        if (exemplar != null && exemplar.getLivro().getId().equals(reserva.getLivroId())) {
            devolverExemplarParaCirculacao(exemplar);
        }

        return ReservaResponse.fromEntity(reserva);
    }

    @Transactional
    public int expirarReservasVencidas() {
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        List<Reserva> reservasVencidas = reservaRepository
                .findByStatusAndDataExpiracaoBeforeOrderByDataExpiracaoAscCreatedAtAsc(
                        ReservaStatus.DISPONIBILIZADA, hoje
                );
        int expiradas = 0;

        for (Reserva reserva : reservasVencidas) {
            if (reserva.getStatus() != ReservaStatus.DISPONIBILIZADA
                    || reserva.getDataExpiracao() == null
                    || !hoje.isAfter(reserva.getDataExpiracao())) {
                continue;
            }

            UUID exemplarId = reserva.getExemplarId();
            if (exemplarId == null) {
                throw new ReservaNaoPermitidaException("Reserva disponibilizada sem exemplar associado.");
            }

            Exemplar exemplar = exemplarRepository.findByIdForUpdate(exemplarId)
                    .orElseThrow(() -> new ReservaNaoPermitidaException(
                            "Exemplar associado à reserva não foi encontrado."
                    ));
            if (exemplar.getLivro() == null || !reserva.getLivroId().equals(exemplar.getLivro().getId())) {
                throw new ReservaNaoPermitidaException("Exemplar associado não pertence ao livro da reserva.");
            }

            reserva.setStatus(ReservaStatus.EXPIRADA);
            reserva.setDataExpiracao(null);
            reservaRepository.saveAndFlush(reserva);
            devolverExemplarParaCirculacao(exemplar);
            log.info("Reserva expirada. reservaId={} exemplarId={}", reserva.getId(), exemplarId);
            expiradas++;
        }

        return expiradas;
    }

    @Transactional
    public boolean disponibilizarExemplarParaProximaReserva(UUID livroId, UUID exemplarId) {
        Exemplar exemplar = exemplarRepository.findByIdForUpdate(exemplarId)
                .orElseThrow(() -> new ReservaNaoPermitidaException("Exemplar informado para disponibilização não foi encontrado."));
        if (exemplar.getLivro() == null || !livroId.equals(exemplar.getLivro().getId())) {
            throw new ReservaNaoPermitidaException("Exemplar informado não pertence ao livro da fila de reserva.");
        }
        if (exemplar.getStatus() == ExemplarStatus.PERDIDO || exemplar.getStatus() == ExemplarStatus.BAIXADO
                || emprestimoRepository.existsByExemplarIdAndStatus(exemplarId, EmprestimoStatus.ATIVO)
                || reservaRepository.existsByExemplarIdAndStatusIn(exemplarId, STATUS_RESERVA_ATIVA)) {
            throw new ReservaNaoPermitidaException("Exemplar indisponível para a fila de reservas.");
        }
        travarLivro(livroId);
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        Reserva reserva = reservaRepository.findFirstByLivroIdAndStatusOrderByDataReservaAscCreatedAtAsc(
                livroId, ReservaStatus.PENDENTE
        ).orElse(null);

        if (reserva == null) {
            return false;
        }

        reserva.setStatus(ReservaStatus.DISPONIBILIZADA);
        reserva.setExemplarId(exemplarId);
        reserva.setDataExpiracao(hoje.plusDays(3));
        exemplar.setStatus(ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA);
        exemplarRepository.saveAndFlush(exemplar);
        reservaRepository.saveAndFlush(reserva);
        return true;
    }

    @Transactional
    public void devolverExemplarParaCirculacao(Exemplar exemplar) {
        UUID id = exemplar.getId();
        if (exemplar.getStatus() == ExemplarStatus.PERDIDO || exemplar.getStatus() == ExemplarStatus.BAIXADO
                || emprestimoRepository.existsByExemplarIdAndStatus(id, EmprestimoStatus.ATIVO)
                || reservaRepository.existsByExemplarIdAndStatusIn(id, STATUS_RESERVA_ATIVA)) {
            return;
        }
        if (!disponibilizarExemplarParaProximaReserva(exemplar.getLivro().getId(), id)) {
            exemplar.setStatus(ExemplarStatus.DISPONIVEL);
            exemplarRepository.saveAndFlush(exemplar);
        }
    }

    private void travarLivro(UUID livroId) {
        livroRepository.findByIdForUpdate(livroId)
                .orElseThrow(() -> new LivroNaoEncontradoException(livroId));
    }

    private void validarReservaRequest(CreateReservaRequest createReservaRequest) {

        if (!usuarioRepository.existsById(createReservaRequest.usuarioId())) {
            throw new UsuarioNaoEncontradoException(createReservaRequest.usuarioId());
        }

        if (!livroRepository.existsById(createReservaRequest.livroId())) {
            throw new LivroNaoEncontradoException(createReservaRequest.livroId());
        }

        if (emprestimoRepository.existsByUsuarioIdAndLivroIdAndStatus(
                createReservaRequest.usuarioId(),
                createReservaRequest.livroId(),
                EmprestimoStatus.ATIVO
        )) {
            throw new ReservaNaoPermitidaException("O usuário já possui empréstimo ativo deste livro.");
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
