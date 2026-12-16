package com.fiap.biblioteca.livro.controller;

import com.fiap.biblioteca.livro.dto.CreateLivroRequest;
import com.fiap.biblioteca.livro.dto.LivroFiltroRequest;
import com.fiap.biblioteca.livro.dto.LivroResponse;
import com.fiap.biblioteca.livro.dto.UpdateLivroRequest;
import com.fiap.biblioteca.livro.service.LivroService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/livros")
@Tag(name = "Livros")
public class LivroController {

    private final LivroService livroService;

    public LivroController(LivroService livroService) {
        this.livroService = livroService;
    }

    @PostMapping
    @Operation(summary = "Cadastrar livro", description = "ISBN-13 válido e único; título e autor são obrigatórios. Conflito: ISBN_DUPLICADO.")
    @ApiResponse(responseCode = "201", description = "Livro criado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<LivroResponse> criarLivro(
            @RequestBody @Valid CreateLivroRequest request) {

        LivroResponse livroSalvo = livroService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(livroSalvo);
    }

    @GetMapping
    @Operation(summary = "Listar livros", description = "Filtros opcionais combinados. Ordenação padrão por ID crescente.")
    @ApiResponse(responseCode = "200", description = "Página de livros")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    public ResponseEntity<Page<LivroResponse>> listarLivros(
            @Parameter(description = "Trecho do título, sem diferenciar maiúsculas e minúsculas.")
            @RequestParam(required = false) String titulo,
            @Parameter(description = "Trecho do autor, sem diferenciar maiúsculas e minúsculas.")
            @RequestParam(required = false) String autor,
            @Parameter(description = "ISBN exato.")
            @RequestParam(required = false) String isbn,
            @Parameter(description = "true: possui exemplar disponível; false: não possui exemplar disponível.")
            @RequestParam(required = false) Boolean disponivel,
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        LivroFiltroRequest filtro = new LivroFiltroRequest(titulo, autor, isbn, disponivel);
        return ResponseEntity.ok(livroService.listarTodos(filtro, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar livro por ID", description = "Erro 404: LIVRO_NAO_ENCONTRADO.")
    @ApiResponse(responseCode = "200", description = "Livro encontrado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    public ResponseEntity<LivroResponse> buscarLivro(@PathVariable UUID id) {
        return ResponseEntity.ok(livroService.buscarPorId(id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar livro parcialmente", description = "Campos omitidos não são alterados; título e autor em branco são ignorados. ISBN, quando informado, deve ser válido e único. Erros: LIVRO_NAO_ENCONTRADO, ISBN_DUPLICADO.")
    @ApiResponse(responseCode = "200", description = "Livro atualizado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<LivroResponse> atualizarLivro(
            @PathVariable UUID id, @RequestBody @Valid UpdateLivroRequest request) {
        return ResponseEntity.ok(livroService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir livro", description = "Erro 404: LIVRO_NAO_ENCONTRADO. Vínculos existentes podem impedir a exclusão por integridade.")
    @ApiResponse(responseCode = "204", description = "Livro excluído")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<Void> deletarLivro(@PathVariable UUID id) {
        livroService.deletar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
