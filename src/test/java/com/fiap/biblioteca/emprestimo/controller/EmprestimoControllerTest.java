package com.fiap.biblioteca.emprestimo.controller;

import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import com.fiap.biblioteca.usuario.entity.Usuario;
import com.fiap.biblioteca.usuario.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmprestimoControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private LivroRepository livroRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ExemplarRepository exemplarRepository;

    @Test
    void deveRetornarIdNaCriacaoConsultaListagemEDevolucao() throws Exception {
        Livro livro = livroRepository.saveAndFlush(new Livro("Livro", "Autor", UUID.randomUUID().toString()));
        Usuario usuario = new Usuario();
        usuario.setNome("Usuario");
        usuario.setEmail(UUID.randomUUID() + "@example.com");
        usuarioRepository.saveAndFlush(usuario);
        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoTombo(UUID.randomUUID().toString());
        exemplar.setStatus(ExemplarStatus.DISPONIVEL);
        exemplarRepository.saveAndFlush(exemplar);

        String body = "{\"usuarioId\":\"" + usuario.getId() + "\",\"livroId\":\"" + livro.getId() + "\"}";
        String json = mockMvc.perform(post("/emprestimos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.livroId").value(livro.getId().toString()))
                .andExpect(jsonPath("$.titulo").value(livro.getTitulo()))
                .andExpect(jsonPath("$.autor").value(livro.getAutor()))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(json, "$.id");
        UUID.fromString(id);

        mockMvc.perform(get("/emprestimos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value(livro.getTitulo()))
                .andExpect(jsonPath("$.autor").value(livro.getAutor()));
        mockMvc.perform(get("/emprestimos").param("usuarioId", usuario.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id))
                .andExpect(jsonPath("$.content[0].livroId").value(livro.getId().toString()))
                .andExpect(jsonPath("$.content[0].titulo").value(livro.getTitulo()))
                .andExpect(jsonPath("$.content[0].autor").value(livro.getAutor()))
                .andExpect(jsonPath("$.page.totalElements").value(1));
        mockMvc.perform(patch("/emprestimos/{id}/devolucao", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value(livro.getTitulo()))
                .andExpect(jsonPath("$.autor").value(livro.getAutor()))
                .andExpect(jsonPath("$.status").value("ENCERRADO"));
    }
}
