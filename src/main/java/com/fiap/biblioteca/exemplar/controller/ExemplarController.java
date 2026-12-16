package com.fiap.biblioteca.exemplar.controller;

import com.fiap.biblioteca.exemplar.dto.CreateExemplarRequest;
import com.fiap.biblioteca.exemplar.dto.ExemplarResponse;
import com.fiap.biblioteca.exemplar.dto.UpdateExemplarRequest;
import com.fiap.biblioteca.exemplar.service.ExemplarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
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
    @Operation(summary = "Listar exemplares", description = "Ordenação padrão por ID crescente.")
    public ResponseEntity<Page<ExemplarResponse>> listar(
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(exemplarService.listarTodos(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar exemplar por ID", description = "Erro 404: EXEMPLAR_NAO_ENCONTRADO.")
    @ApiResponse(responseCode = "200", description = "Exemplar encontrado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    public ResponseEntity<ExemplarResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(exemplarService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar exemplar", description = "Informe livro existente e código de tombo único. Uma reserva pendente pode receber o exemplar imediatamente. Erros: LIVRO_NAO_ENCONTRADO, CODIGO_TOMBO_DUPLICADO.")
    @ApiResponse(responseCode = "201", description = "Exemplar criado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<ExemplarResponse> criar(@RequestBody @Valid CreateExemplarRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(exemplarService.criar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar exemplar", description = "Campos são opcionais; o status não pode ser alterado diretamente. Troca de livro exige exemplar disponível, sem histórico e sem fila pendente no livro anterior. Erros: EXEMPLAR_NAO_ENCONTRADO, LIVRO_NAO_ENCONTRADO, CODIGO_TOMBO_DUPLICADO, EXEMPLAR_OPERACAO_NAO_PERMITIDA.")
    @ApiResponse(responseCode = "200", description = "Exemplar atualizado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<ExemplarResponse> atualizar(@PathVariable UUID id,
                                                     @RequestBody @Valid UpdateExemplarRequest request) {
        return ResponseEntity.ok(exemplarService.atualizar(id, request));
    }

    @PatchMapping("/{id}/baixa")
    @Operation(summary = "Dar baixa em exemplar", description = "Remoção lógica com preservação do histórico; " +
            "não permitida com empréstimo ou reserva ativa. Erros: EXEMPLAR_NAO_ENCONTRADO, " +
            "EXEMPLAR_OPERACAO_NAO_PERMITIDA.")
    @ApiResponse(responseCode = "200", description = "Exemplar baixado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<ExemplarResponse> baixar(@PathVariable UUID id) {
        return ResponseEntity.ok(exemplarService.baixar(id));
    }
}
