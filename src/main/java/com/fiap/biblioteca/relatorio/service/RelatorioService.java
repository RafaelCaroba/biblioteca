package com.fiap.biblioteca.relatorio.service;

import com.fiap.biblioteca.relatorio.dto.LivroMaisEmprestadoResponse;
import com.fiap.biblioteca.relatorio.repository.LivroMaisEmprestadoProjection;
import com.fiap.biblioteca.relatorio.repository.RelatorioRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RelatorioService {

    private final RelatorioRepository relatorioRepository;

    public RelatorioService(RelatorioRepository relatorioRepository) {
        this.relatorioRepository = relatorioRepository;
    }

    @Transactional(readOnly = true)
    public List<LivroMaisEmprestadoResponse> buscarTop20LivrosMaisEmprestados() {
        List<LivroMaisEmprestadoProjection> resultados =
                relatorioRepository.buscarTop20LivrosMaisEmprestados(PageRequest.of(0, 20));
        List<LivroMaisEmprestadoResponse> resposta = new ArrayList<>(resultados.size());
        for (int i = 0; i < resultados.size(); i++) {
            LivroMaisEmprestadoProjection resultado = resultados.get(i);
            resposta.add(new LivroMaisEmprestadoResponse(
                    i + 1,
                    resultado.getLivroId(),
                    resultado.getTitulo(),
                    resultado.getAutor(),
                    resultado.getTotalEmprestimos()
            ));
        }
        return List.copyOf(resposta);
    }
}
