package com.fiap.biblioteca.livro.controller;

import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LivroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private ExemplarRepository exemplarRepository;

    @Test
    void filtraLivrosPorTextoIsbnEDisponibilidade() throws Exception {
        Livro disponivel = livroRepository.saveAndFlush(
                new Livro("Domain Driven Design", "Eric Evans", "9780321125217")
        );
        Livro emprestado = livroRepository.saveAndFlush(
                new Livro("Refactoring", "Martin Fowler", "9780132350884")
        );
        livroRepository.saveAndFlush(new Livro("Clean Code", "Robert Martin", "9780132350885"));
        salvarExemplar(disponivel, ExemplarStatus.DISPONIVEL);
        salvarExemplar(emprestado, ExemplarStatus.EMPRESTADO);

        mockMvc.perform(get("/livros").param("titulo", "dOmAiN dRiVeN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(disponivel.getId().toString()));

        mockMvc.perform(get("/livros").param("autor", "MARTIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));

        mockMvc.perform(get("/livros").param("isbn", "9780132350884"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(emprestado.getId().toString()));

        mockMvc.perform(get("/livros").param("disponivel", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(disponivel.getId().toString()));

        mockMvc.perform(get("/livros").param("disponivel", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void paginaLivrosEAplicaLimiteDeTamanho() throws Exception {
        livroRepository.saveAndFlush(new Livro("Livro A", "Autor", "9780321125217"));
        livroRepository.saveAndFlush(new Livro("Livro B", "Autor", "9780132350884"));
        livroRepository.saveAndFlush(new Livro("Livro C", "Autor", "9780201633610"));

        mockMvc.perform(get("/livros").param("page", "1").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.number").value(1))
                .andExpect(jsonPath("$.page.size").value(1))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.totalPages").value(3));

        mockMvc.perform(get("/livros").param("size", "101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.size").value(100));
    }

    @Test
    void filtroDeTituloTrataCaracteresLikeComoTextoLiteral() throws Exception {
        Livro livro = livroRepository.saveAndFlush(
                new Livro("Livro 100% seguro", "Autor", UUID.randomUUID().toString())
        );

        mockMvc.perform(get("/livros").param("titulo", "100%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(livro.getId().toString()));
    }

    private void salvarExemplar(Livro livro, ExemplarStatus status) {
        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoTombo(UUID.randomUUID().toString());
        exemplar.setStatus(status);
        exemplarRepository.saveAndFlush(exemplar);
    }
}
