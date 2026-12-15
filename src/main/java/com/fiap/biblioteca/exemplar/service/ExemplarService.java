package com.fiap.biblioteca.exemplar.service;

import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.exception.ExemplarNaoEncontradoException;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.exemplar.dto.CreateExemplarRequest;
import com.fiap.biblioteca.exemplar.dto.ExemplarResponse;
import com.fiap.biblioteca.exemplar.dto.UpdateExemplarRequest;
import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.exception.CodigoTomboDuplicadoException;
import com.fiap.biblioteca.exemplar.exception.ExemplarOperacaoNaoPermitidaException;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.exception.LivroNaoEncontradoException;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import com.fiap.biblioteca.reserva.repository.ReservaRepository;
import com.fiap.biblioteca.reserva.service.ReservaService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Service
public class ExemplarService {
    private static final Set<ReservaStatus> RESERVAS_ATIVAS =
            Set.of(ReservaStatus.PENDENTE, ReservaStatus.DISPONIBILIZADA);

    private final ExemplarRepository exemplarRepository;
    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final ReservaRepository reservaRepository;
    private final ReservaService reservaService;

    public ExemplarService(ExemplarRepository exemplarRepository, LivroRepository livroRepository,
                           EmprestimoRepository emprestimoRepository, ReservaRepository reservaRepository,
                           ReservaService reservaService) {
        this.exemplarRepository = exemplarRepository;
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.reservaRepository = reservaRepository;
        this.reservaService = reservaService;
    }

    @Transactional
    public ExemplarResponse criar(CreateExemplarRequest request) {
        Livro livro = travarLivro(request.livroId());
        String codigo = request.codigoTombo().trim();
        if (exemplarRepository.existsByCodigoTombo(codigo)) {
            throw new CodigoTomboDuplicadoException(codigo);
        }
        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoTombo(codigo);
        exemplar.setStatus(ExemplarStatus.DISPONIVEL);
        exemplarRepository.saveAndFlush(exemplar);
        reservaService.disponibilizarExemplarParaProximaReserva(livro.getId(), exemplar.getId());
        return ExemplarResponse.fromEntity(exemplar);
    }

    @Transactional(readOnly = true)
    public Page<ExemplarResponse> listarTodos(Pageable pageable) {
        return exemplarRepository.findAll(pageable).map(ExemplarResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public ExemplarResponse buscarPorId(UUID id) {
        return exemplarRepository.findById(id).map(ExemplarResponse::fromEntity)
                .orElseThrow(() -> new ExemplarNaoEncontradoException(id));
    }

    @Transactional
    public ExemplarResponse atualizar(UUID id, UpdateExemplarRequest request) {
        Exemplar exemplar = buscarParaAlteracao(id);
        if (request.status() != null && request.status() != exemplar.getStatus()) {
            throw new ExemplarOperacaoNaoPermitidaException("O status do exemplar é controlado pelos fluxos de negócio.");
        }
        if (request.codigoTombo() != null) {
            String codigo = request.codigoTombo().trim();
            if (exemplarRepository.existsByCodigoTomboAndIdNot(codigo, id)) {
                throw new CodigoTomboDuplicadoException(codigo);
            }
            exemplar.setCodigoTombo(codigo);
        }
        boolean mudouLivro = request.livroId() != null && !request.livroId().equals(exemplar.getLivro().getId());
        if (mudouLivro) {
            UUID livroAnteriorId = exemplar.getLivro().getId();
            UUID novoLivroId = request.livroId();
            Livro novoLivro;
            if (livroAnteriorId.compareTo(novoLivroId) < 0) {
                travarLivro(livroAnteriorId);
                novoLivro = travarLivro(novoLivroId);
            } else {
                novoLivro = travarLivro(novoLivroId);
                travarLivro(livroAnteriorId);
            }
            if (exemplar.getStatus() != ExemplarStatus.DISPONIVEL
                    || emprestimoRepository.existsByExemplarId(id)
                    || reservaRepository.existsByExemplarId(id)
                    || reservaRepository.existsByLivroIdAndStatus(livroAnteriorId, ReservaStatus.PENDENTE)) {
                throw new ExemplarOperacaoNaoPermitidaException(
                        "Não é possível trocar o livro de um exemplar indisponível, com histórico ou com fila pendente.");
            }
            exemplar.setLivro(novoLivro);
        }
        exemplarRepository.saveAndFlush(exemplar);
        if (mudouLivro) {
            reservaService.disponibilizarExemplarParaProximaReserva(exemplar.getLivro().getId(), id);
        }
        return ExemplarResponse.fromEntity(exemplar);
    }

    @Transactional
    public ExemplarResponse baixar(UUID id) {
        Exemplar exemplar = buscarParaAlteracao(id);
        if (exemplar.getStatus() == ExemplarStatus.EMPRESTADO
                || exemplar.getStatus() == ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA
                || emprestimoRepository.existsByExemplarIdAndStatus(id, EmprestimoStatus.ATIVO)
                || reservaRepository.existsByExemplarIdAndStatusIn(id, RESERVAS_ATIVAS)) {
            throw new ExemplarOperacaoNaoPermitidaException(
                    "Não é possível retirar um exemplar com empréstimo ou reserva ativa.");
        }
        exemplar.setStatus(ExemplarStatus.BAIXADO);
        exemplarRepository.saveAndFlush(exemplar);
        return ExemplarResponse.fromEntity(exemplar);
    }

    private Exemplar buscarParaAlteracao(UUID id) {
        return exemplarRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ExemplarNaoEncontradoException(id));
    }

    private Livro travarLivro(UUID id) {
        return livroRepository.findByIdForUpdate(id).orElseThrow(() -> new LivroNaoEncontradoException(id));
    }
}
