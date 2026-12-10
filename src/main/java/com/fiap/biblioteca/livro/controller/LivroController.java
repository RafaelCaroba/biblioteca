package com.fiap.biblioteca.livro.controller;

import com.fiap.biblioteca.livro.dto.CreateLivroRequest;
import com.fiap.biblioteca.livro.dto.LivroResponse;
import com.fiap.biblioteca.livro.dto.UpdateLivroRequest;
import com.fiap.biblioteca.livro.service.LivroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroService livroService;

    public LivroController(LivroService livroService) {
        this.livroService = livroService;
    }

    @PostMapping
    public ResponseEntity<LivroResponse> criarLivro(
            @RequestBody @Valid CreateLivroRequest request) {

        LivroResponse livroSalvo = livroService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(livroSalvo);
    }

    @GetMapping
    public ResponseEntity<List<LivroResponse>> listarLivros() {
        return ResponseEntity.ok(livroService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LivroResponse> buscarLivro(@PathVariable UUID id) {
        return ResponseEntity.ok(livroService.buscarPorId(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<LivroResponse> atualizarLivro(
            @PathVariable UUID id, @RequestBody @Valid UpdateLivroRequest request) {
        return ResponseEntity.ok(livroService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<LivroResponse> deletarLivro(@PathVariable UUID id) {
        livroService.deletar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
