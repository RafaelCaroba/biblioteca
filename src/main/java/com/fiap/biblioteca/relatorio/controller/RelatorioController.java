package com.fiap.biblioteca.relatorio.controller;

import com.fiap.biblioteca.relatorio.dto.LivroMaisEmprestadoResponse;
import com.fiap.biblioteca.relatorio.service.RelatorioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/relatorios")
@Tag(name = "Relatórios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/livros-mais-emprestados")
    @Operation(summary = "Consultar os livros mais emprestados", description = "Retorna até 20 livros classificados pelo total de empréstimos, incluindo ativos e encerrados.")
    public ResponseEntity<List<LivroMaisEmprestadoResponse>> buscarTop20LivrosMaisEmprestados() {
        return ResponseEntity.ok(relatorioService.buscarTop20LivrosMaisEmprestados());
    }
}
