package com.fiap.biblioteca.emprestimo.service;

import com.fiap.biblioteca.emprestimo.dto.CreateEmprestimoRequest;
import com.fiap.biblioteca.emprestimo.dto.EmprestimoFiltroRequest;
import com.fiap.biblioteca.emprestimo.dto.EmprestimoResponse;
import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.exception.EmprestimoNaoAtivoException;
import com.fiap.biblioteca.emprestimo.exception.EmprestimoNaoEncontradoException;
import com.fiap.biblioteca.emprestimo.exception.ExemplarIndisponivelException;
import com.fiap.biblioteca.emprestimo.exception.ExemplarNaoEncontradoException;
import com.fiap.biblioteca.emprestimo.exception.UsuarioComEmprestimoAtivoException;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoSpecifications;
import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final ExemplarRepository exemplarRepository;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            ExemplarRepository exemplarRepository
    ) {
        this.emprestimoRepository = emprestimoRepository;
        this.exemplarRepository = exemplarRepository;
    }

    @Transactional
    public EmprestimoResponse criarEmprestimo(CreateEmprestimoRequest request) {

        validarCriacaoEmprestimo(request);
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        Exemplar exemplarDisponivel = buscarExemplarDisponivel(request);
        exemplarDisponivel.setStatus(ExemplarStatus.EMPRESTADO);

        Emprestimo emprestimo = new Emprestimo(
                request.usuarioId(),
                exemplarDisponivel.getId(),
                hoje,
                hoje.plusDays(14),
                EmprestimoStatus.ATIVO
        );

        exemplarRepository.save(exemplarDisponivel);
        return EmprestimoResponse.fromEntity(emprestimoRepository.saveAndFlush(emprestimo));
    }

    @Transactional(readOnly = true)
    public List<EmprestimoResponse> buscarEmprestimos() {
        return buscarEmprestimos(new EmprestimoFiltroRequest(
                null,
                null,
                null,
                null,
                null,
                null
        ));
    }

    @Transactional(readOnly = true)
    public List<EmprestimoResponse> buscarEmprestimos(EmprestimoFiltroRequest filtro) {
        return emprestimoRepository.findAll(EmprestimoSpecifications.comFiltro(filtro))
                .stream()
                .map(EmprestimoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmprestimoResponse buscarEmprestimoPorId(UUID emprestimoId) {
        return emprestimoRepository.findById(emprestimoId)
                .map(EmprestimoResponse::fromEntity)
                .orElseThrow(() -> new EmprestimoNaoEncontradoException(emprestimoId));
    }

    @Transactional
    public EmprestimoResponse devolverEmprestimo(UUID emprestimoId) {

        Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
                .orElseThrow(() ->  new EmprestimoNaoEncontradoException(emprestimoId));

        if (emprestimo.getStatus() != EmprestimoStatus.ATIVO) {
            throw new EmprestimoNaoAtivoException(emprestimoId);
        }

        emprestimo.setDataDevolucaoEfetiva(LocalDate.now(ZoneId.of("America/Sao_Paulo")));
        emprestimo.setStatus(EmprestimoStatus.ENCERRADO);
        Exemplar exemplar = exemplarRepository.findById(emprestimo.getExemplarId())
                .orElseThrow(() -> new ExemplarNaoEncontradoException(emprestimo.getExemplarId()));
        exemplar.setStatus(ExemplarStatus.DISPONIVEL);

        exemplarRepository.saveAndFlush(exemplar);
        return EmprestimoResponse.fromEntity(emprestimoRepository.saveAndFlush(emprestimo));
    }

    private void validarCriacaoEmprestimo(CreateEmprestimoRequest request) {

        if (emprestimoRepository.existsByUsuarioIdAndStatus(request.usuarioId(), EmprestimoStatus.ATIVO)){
            throw new UsuarioComEmprestimoAtivoException(request.usuarioId());
        }
    }

    private Exemplar buscarExemplarDisponivel(CreateEmprestimoRequest request) {
        return exemplarRepository.findFirstByLivroIdAndStatusOrderByCreatedAtAsc(
                        request.livroId(),
                        ExemplarStatus.DISPONIVEL
                )
                .orElseThrow(() -> new ExemplarIndisponivelException(request.livroId()));
    }
}
