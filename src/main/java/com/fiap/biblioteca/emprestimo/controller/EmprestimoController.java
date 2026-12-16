package com.fiap.biblioteca.emprestimo.controller;

import com.fiap.biblioteca.emprestimo.dto.CreateEmprestimoRequest;
import com.fiap.biblioteca.emprestimo.dto.EmprestimoFiltroRequest;
import com.fiap.biblioteca.emprestimo.dto.EmprestimoResponse;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.service.EmprestimoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
import java.util.UUID;

@RestController
@RequestMapping("/emprestimos")
@Tag(name = "Empréstimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    public EmprestimoController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @PostMapping
    @Operation(summary = "Criar empréstimo", description = "Informe usuário e livro. Seleciona exemplar disponível, respeita o limite de um empréstimo ativo por usuário e define devolução para 14 dias corridos. Erros: USUARIO_NAO_ENCONTRADO, USUARIO_COM_EMPRESTIMO_ATIVO, EXEMPLAR_INDISPONIVEL.")
    @ApiResponse(responseCode = "201", description = "Empréstimo criado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<EmprestimoResponse> criarEmprestimo(
            @RequestBody @Valid CreateEmprestimoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(emprestimoService.criarEmprestimo(request));
    }

    @GetMapping
    @Operation(summary = "Listar empréstimos", description = "Filtros opcionais combinados. Ordenação padrão por data do empréstimo e ID decrescentes.")
    @ApiResponse(responseCode = "200", description = "Página de empréstimos")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    public ResponseEntity<Page<EmprestimoResponse>> buscarEmprestimos(
            @RequestParam(required = false) UUID usuarioId,
            @RequestParam(required = false) UUID exemplarId,
            @RequestParam(required = false) EmprestimoStatus status,
            @Parameter(description = "Data inicial inclusiva do empréstimo, formato AAAA-MM-DD.") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataEmprestimoInicio,
            @Parameter(description = "Data final inclusiva do empréstimo, formato AAAA-MM-DD.") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataEmprestimoFim,
            @Parameter(description = "Quando true, retorna apenas empréstimos ativos com devolução prevista anterior a hoje.") @RequestParam(required = false) Boolean somenteAtrasados,
            @ParameterObject @PageableDefault(size = 20, sort = {"dataEmprestimo", "id"}, direction = Sort.Direction.DESC) Pageable pageable
    ) {
        EmprestimoFiltroRequest filtro = new EmprestimoFiltroRequest(
                usuarioId,
                exemplarId,
                status,
                dataEmprestimoInicio,
                dataEmprestimoFim,
                somenteAtrasados
        );
        return ResponseEntity.ok(emprestimoService.buscarEmprestimos(filtro, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar empréstimo por ID", description = "Erro 404: EMPRESTIMO_NAO_ENCONTRADO.")
    @ApiResponse(responseCode = "200", description = "Empréstimo encontrado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    public ResponseEntity<EmprestimoResponse> buscarEmprestimoPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(emprestimoService.buscarEmprestimoPorId(id));
    }

    @PatchMapping("/{id}/devolucao")
    @Operation(summary = "Devolver empréstimo", description = "Encerra empréstimo ativo e retorna o exemplar à circulação, atendendo a fila de reservas quando houver. Erros: EMPRESTIMO_NAO_ENCONTRADO, EMPRESTIMO_NAO_ATIVO.")
    @ApiResponse(responseCode = "200", description = "Empréstimo encerrado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<EmprestimoResponse> devolverEmprestimo(@PathVariable UUID id) {
        return ResponseEntity.ok(emprestimoService.devolverEmprestimo(id));
    }
}
