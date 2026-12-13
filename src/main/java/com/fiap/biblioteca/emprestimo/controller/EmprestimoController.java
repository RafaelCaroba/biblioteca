package com.fiap.biblioteca.emprestimo.controller;

import com.fiap.biblioteca.emprestimo.dto.CreateEmprestimoRequest;
import com.fiap.biblioteca.emprestimo.dto.EmprestimoFiltroRequest;
import com.fiap.biblioteca.emprestimo.dto.EmprestimoResponse;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.service.EmprestimoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    public EmprestimoController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @PostMapping
    public ResponseEntity<EmprestimoResponse> criarEmprestimo(
            @RequestBody @Valid CreateEmprestimoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(emprestimoService.criarEmprestimo(request));
    }

    @GetMapping
    public ResponseEntity<List<EmprestimoResponse>> buscarEmprestimos(
            @RequestParam(required = false) UUID usuarioId,
            @RequestParam(required = false) UUID exemplarId,
            @RequestParam(required = false) EmprestimoStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataEmprestimoInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataEmprestimoFim,
            @RequestParam(required = false) Boolean somenteAtrasados
    ) {
        EmprestimoFiltroRequest filtro = new EmprestimoFiltroRequest(
                usuarioId,
                exemplarId,
                status,
                dataEmprestimoInicio,
                dataEmprestimoFim,
                somenteAtrasados
        );
        return ResponseEntity.ok(emprestimoService.buscarEmprestimos(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmprestimoResponse> buscarEmprestimoPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(emprestimoService.buscarEmprestimoPorId(id));
    }

    @PatchMapping("/{id}/devolucao")
    public ResponseEntity<EmprestimoResponse> devolverEmprestimo(@PathVariable UUID id) {
        return ResponseEntity.ok(emprestimoService.devolverEmprestimo(id));
    }
}
