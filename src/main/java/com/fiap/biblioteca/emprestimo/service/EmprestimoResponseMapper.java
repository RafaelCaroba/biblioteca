package com.fiap.biblioteca.emprestimo.service;

import com.fiap.biblioteca.emprestimo.dto.EmprestimoResponse;
import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoLivroProjection;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class EmprestimoResponseMapper {

    private final EmprestimoRepository emprestimoRepository;

    public EmprestimoResponseMapper(EmprestimoRepository emprestimoRepository) {
        this.emprestimoRepository = emprestimoRepository;
    }

    public EmprestimoResponse toResponse(Emprestimo emprestimo) {
        return toResponses(List.of(emprestimo)).getFirst();
    }

    public List<EmprestimoResponse> toResponses(List<Emprestimo> emprestimos) {
        if (emprestimos.isEmpty()) {
            return List.of();
        }

        List<UUID> emprestimoIds = emprestimos.stream().map(Emprestimo::getId).toList();
        Map<UUID, EmprestimoLivroProjection> dadosLivroPorEmprestimo = emprestimoRepository
                .buscarDadosDosLivrosPorEmprestimoIds(emprestimoIds)
                .stream()
                .collect(Collectors.toMap(EmprestimoLivroProjection::getEmprestimoId, Function.identity()));

        return emprestimos.stream()
                .map(emprestimo -> {
                    EmprestimoLivroProjection dadosLivro = dadosLivroPorEmprestimo.get(emprestimo.getId());
                    if (dadosLivro == null) {
                        throw new IllegalStateException(
                                "Dados do livro não encontrados para o empréstimo: " + emprestimo.getId()
                        );
                    }
                    return EmprestimoResponse.fromEntity(
                            emprestimo,
                            dadosLivro.getLivroId(),
                            dadosLivro.getTitulo(),
                            dadosLivro.getAutor()
                    );
                })
                .toList();
    }

    public Page<EmprestimoResponse> toPage(Page<Emprestimo> emprestimos) {
        return new PageImpl<>(
                toResponses(emprestimos.getContent()),
                emprestimos.getPageable(),
                emprestimos.getTotalElements()
        );
    }
}
