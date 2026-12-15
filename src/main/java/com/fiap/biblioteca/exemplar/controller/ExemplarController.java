package com.fiap.biblioteca.exemplar.controller;

import com.fiap.biblioteca.exemplar.dto.CreateExemplarRequest;
import com.fiap.biblioteca.exemplar.dto.ExemplarResponse;
import com.fiap.biblioteca.exemplar.dto.UpdateExemplarRequest;
import com.fiap.biblioteca.exemplar.service.ExemplarService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/exemplares")
@Tag(name = "Exemplares")
public class ExemplarController {
    private final ExemplarService exemplarService;

    public ExemplarController(ExemplarService exemplarService) {
        this.exemplarService = exemplarService;
    }

    @GetMapping
    public ResponseEntity<Page<ExemplarResponse>> listar(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(exemplarService.listarTodos(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExemplarResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(exemplarService.buscarPorId(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Exemplar criado")
    public ResponseEntity<ExemplarResponse> criar(@RequestBody @Valid CreateExemplarRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(exemplarService.criar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExemplarResponse> atualizar(@PathVariable UUID id,
                                                     @RequestBody @Valid UpdateExemplarRequest request) {
        return ResponseEntity.ok(exemplarService.atualizar(id, request));
    }

    @PatchMapping("/{id}/baixa")
    public ResponseEntity<ExemplarResponse> baixar(@PathVariable UUID id) {
        return ResponseEntity.ok(exemplarService.baixar(id));
    }
}
