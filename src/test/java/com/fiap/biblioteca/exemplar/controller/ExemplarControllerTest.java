package com.fiap.biblioteca.exemplar.controller;

import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ExemplarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private ExemplarRepository exemplarRepository;

    private Livro livro;

    @BeforeEach
    void setUp() {
        livro = livroRepository.saveAndFlush(new Livro("DDD", "Eric Evans", "9780321125217"));
    }

    @Test
    void deveListarExemplaresEConsultarPorId() throws Exception {
        Exemplar exemplar = salvarExemplar("TOMBO-001", ExemplarStatus.DISPONIVEL);

        mockMvc.perform(get("/exemplares"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(exemplar.getId().toString()))
                .andExpect(jsonPath("$.content[0].livroId").value(livro.getId().toString()))
                .andExpect(jsonPath("$.content[0].codigoTombo").value("TOMBO-001"))
                .andExpect(jsonPath("$.content[0].status").value("DISPONIVEL"))
                .andExpect(jsonPath("$.page.size").value(20))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));

        mockMvc.perform(get("/exemplares/{id}", exemplar.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(exemplar.getId().toString()))
                .andExpect(jsonPath("$.livroId").value(livro.getId().toString()))
                .andExpect(jsonPath("$.codigoTombo").value("TOMBO-001"))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));
    }

    @Test
    void deveRetornarListaVazia() throws Exception {
        mockMvc.perform(get("/exemplares"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void deveCriarExemplarDisponivel() throws Exception {
        mockMvc.perform(post("/exemplares")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(livro.getId(), "TOMBO-002")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.livroId").value(livro.getId().toString()))
                .andExpect(jsonPath("$.codigoTombo").value("TOMBO-002"))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));

        mockMvc.perform(get("/exemplares"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].codigoTombo").value("TOMBO-002"));
    }

    @Test
    void deveAtualizarExemplar() throws Exception {
        Exemplar exemplar = salvarExemplar("TOMBO-ANTIGO", ExemplarStatus.DISPONIVEL);

        mockMvc.perform(put("/exemplares/{id}", exemplar.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(livro.getId(), "TOMBO-NOVO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(exemplar.getId().toString()))
                .andExpect(jsonPath("$.codigoTombo").value("TOMBO-NOVO"));

        mockMvc.perform(get("/exemplares/{id}", exemplar.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoTombo").value("TOMBO-NOVO"));
    }

    @Test
    void deveBaixarLogicamenteSemApagarExemplar() throws Exception {
        Exemplar exemplar = salvarExemplar("TOMBO-003", ExemplarStatus.DISPONIVEL);

        mockMvc.perform(patch("/exemplares/{id}/baixa", exemplar.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(exemplar.getId().toString()))
                .andExpect(jsonPath("$.status").value("BAIXADO"));

        mockMvc.perform(get("/exemplares/{id}", exemplar.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(exemplar.getId().toString()))
                .andExpect(jsonPath("$.status").value("BAIXADO"));
    }

    @Test
    void deveRetornar404ParaExemplarInexistente() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(get("/exemplares/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EXEMPLAR_NAO_ENCONTRADO"));
        mockMvc.perform(put("/exemplares/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(livro.getId(), "TOMBO-004")))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/exemplares/{id}/baixa", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRejeitarLivroInexistente() throws Exception {
        mockMvc.perform(post("/exemplares")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(UUID.randomUUID(), "TOMBO-005")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LIVRO_NAO_ENCONTRADO"));
    }

    @Test
    void deveRejeitarCodigoDeTomboDuplicado() throws Exception {
        salvarExemplar("TOMBO-DUPLICADO", ExemplarStatus.DISPONIVEL);
        Exemplar outro = salvarExemplar("TOMBO-OUTRO", ExemplarStatus.DISPONIVEL);

        mockMvc.perform(post("/exemplares")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(livro.getId(), "TOMBO-DUPLICADO")))
                .andExpect(status().isConflict());
        mockMvc.perform(put("/exemplares/{id}", outro.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(livro.getId(), "TOMBO-DUPLICADO")))
                .andExpect(status().isConflict());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"})
    void deveValidarCodigoDeTomboNoPostEPut(String codigo) throws Exception {
        Exemplar exemplar = salvarExemplar("TOMBO-VALIDO", ExemplarStatus.DISPONIVEL);

        mockMvc.perform(post("/exemplares")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(livro.getId(), codigo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO_FALHOU"))
                .andExpect(jsonPath("$.details.codigoTombo").exists());
        mockMvc.perform(put("/exemplares/{id}", exemplar.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request(livro.getId(), codigo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO_FALHOU"))
                .andExpect(jsonPath("$.details.codigoTombo").exists());
    }

    @Test
    void deveRejeitarRetiradaDeExemplarEmprestado() throws Exception {
        Exemplar exemplar = salvarExemplar("TOMBO-EMPRESTADO", ExemplarStatus.EMPRESTADO);

        mockMvc.perform(patch("/exemplares/{id}/baixa", exemplar.getId()))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/exemplares/{id}", exemplar.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EMPRESTADO"));
    }

    @Test
    void deveRejeitarAlteracaoDiretaDeStatus() throws Exception {
        Exemplar exemplar = salvarExemplar("TOMBO-007", ExemplarStatus.DISPONIVEL);

        mockMvc.perform(put("/exemplares/{id}", exemplar.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BAIXADO\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/exemplares/{id}", exemplar.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));
    }

    @Test
    void deveValidarLivroObrigatorioEUuidInvalido() throws Exception {
        mockMvc.perform(post("/exemplares")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoTombo\":\"TOMBO-006\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.livroId").exists());
        mockMvc.perform(get("/exemplares/{id}", "nao-e-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRO_INVALIDO"));
        mockMvc.perform(post("/exemplares")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"livroId\":\"nao-e-uuid\",\"codigoTombo\":\"TOMBO-006\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("JSON_INVALIDO"));
    }

    private Exemplar salvarExemplar(String codigoTombo, ExemplarStatus status) {
        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoTombo(codigoTombo);
        exemplar.setStatus(status);
        return exemplarRepository.saveAndFlush(exemplar);
    }

    private String request(UUID livroId, String codigoTombo) {
        return "{\"livroId\":\"" + livroId + "\",\"codigoTombo\":\"" + codigoTombo + "\"}";
    }
}
