package com.fiap.biblioteca.livro.service;

import com.fiap.biblioteca.livro.dto.CreateLivroRequest;
import com.fiap.biblioteca.livro.dto.LivroResponse;
import com.fiap.biblioteca.livro.dto.UpdateLivroRequest;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class LivroService {

    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    @Transactional
    public LivroResponse criar(CreateLivroRequest request) {
        log.info("Iniciando criação de livro. ISBN: {}", request.isbn());
        log.debug("Payload recebido para criação de livro: {}", request);

        validarCamposRequest(request);

        Livro livro = new Livro();
        livro.setAutor(request.autor().trim());
        livro.setTitulo(request.titulo().trim());
        livro.setIsbn(request.isbn().trim());

        livroRepository.saveAndFlush(livro);
        return LivroResponse.fromEntity(livro);
    }

    @Transactional(readOnly = true)
    public List<LivroResponse> listarTodos() {
        return livroRepository.findAll()
                .stream()
                .map(LivroResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public LivroResponse buscarPorId(UUID id) {
        return livroRepository.findById(id)
                .map(LivroResponse::fromEntity)
                .orElseThrow(() -> new RuntimeException("Livro não encontrado para o id: " + id));
    }

    @Transactional
    public LivroResponse atualizar(UUID id, UpdateLivroRequest request) {
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livro não encontrado para o id: " + id));

        if (request.isbn() != null && !request.isbn().isBlank()) {
            String novoIsbn = request.isbn().trim();

            if (!livro.getIsbn().equals(novoIsbn) && livroRepository.existsByIsbn(novoIsbn)) {
                throw new RuntimeException("O ISBN da requisição já está cadastrado no sistema.");
            }

            livro.setIsbn(novoIsbn);
        }

        if (request.titulo() != null && !request.titulo().isBlank()) livro.setTitulo(request.titulo().trim());
        if (request.autor() != null && !request.autor().isBlank()) livro.setAutor(request.autor().trim());

        livroRepository.saveAndFlush(livro);
        return LivroResponse.fromEntity(livro);
    }

    @Transactional
    public void deletar(UUID id) {
        if (!livroRepository.existsById(id)) {
            throw new RuntimeException("Não existe um livro cadastrado para o id: " + id);
        }

        livroRepository.deleteById(id);
        log.info("Livro removido com sucesso. Id: " + id);
    }

    private void validarCamposRequest(CreateLivroRequest request) {

        if (livroRepository.existsByIsbn(request.isbn().trim())) {
            throw new RuntimeException("O ISBN da requisição já está cadastrado no sistema.");
        }
    }
}
