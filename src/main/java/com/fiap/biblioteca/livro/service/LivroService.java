package com.fiap.biblioteca.livro.service;

import com.fiap.biblioteca.livro.dto.CreateLivroRequest;
import com.fiap.biblioteca.livro.dto.LivroFiltroRequest;
import com.fiap.biblioteca.livro.dto.LivroResponse;
import com.fiap.biblioteca.livro.dto.UpdateLivroRequest;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.exception.IsbnDuplicadoException;
import com.fiap.biblioteca.livro.exception.LivroNaoEncontradoException;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import com.fiap.biblioteca.livro.repository.LivroSpecifications;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;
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
    public Page<LivroResponse> listarTodos(LivroFiltroRequest filtro, Pageable pageable) {
        return livroRepository.findAll(LivroSpecifications.comFiltro(filtro), pageable)
                .map(LivroResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public LivroResponse buscarPorId(UUID id) {
        return livroRepository.findById(id)
                .map(LivroResponse::fromEntity)
                .orElseThrow(() -> new LivroNaoEncontradoException(id));
    }

    @Transactional
    public LivroResponse atualizar(UUID id, UpdateLivroRequest request) {
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException(id));

        if (request.isbn() != null && !request.isbn().isBlank()) {
            String novoIsbn = request.isbn().trim();

            if (!livro.getIsbn().equals(novoIsbn) && livroRepository.existsByIsbn(novoIsbn)) {
                throw new IsbnDuplicadoException(novoIsbn);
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
            throw new LivroNaoEncontradoException(id);
        }

        livroRepository.deleteById(id);
        log.info("Livro removido com sucesso. id={}", id);
    }

    private void validarCamposRequest(CreateLivroRequest request) {

        String isbn = request.isbn().trim();

        if (livroRepository.existsByIsbn(isbn)) {
            throw new IsbnDuplicadoException(isbn);
        }
    }
}
