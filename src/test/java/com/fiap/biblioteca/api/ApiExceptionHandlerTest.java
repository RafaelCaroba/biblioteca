package com.fiap.biblioteca.api;

import com.fiap.biblioteca.livro.exception.IsbnDuplicadoException;
import com.fiap.biblioteca.livro.exception.LivroNaoEncontradoException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.UUID;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new DummyController())
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void deveRetornar404QuandoLivroNaoEncontrado() throws Exception {
        mockMvc.perform(get("/tests/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LIVRO_NAO_ENCONTRADO"));
    }

    @Test
    void deveRetornar404QuandoNaoHaHandler() throws Exception {
        mockMvc.perform(get("/tests/no-handler"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECURSO_NAO_ENCONTRADO"));
    }

    @Test
    void deveRetornar409QuandoIsbnDuplicado() throws Exception {
        mockMvc.perform(get("/tests/isbn-dup"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ISBN_DUPLICADO"));
    }

    @Test
    void deveRetornar400ComDetailsQuandoFalhaValidacao() throws Exception {
        mockMvc.perform(post("/tests/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDACAO_FALHOU"))
                .andExpect(jsonPath("$.details.nome").exists());
    }

    @Test
    void deveRetornar400QuandoPathVariableTemTipoInvalido() throws Exception {
        mockMvc.perform(get("/tests/type/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRO_INVALIDO"))
                .andExpect(jsonPath("$.details.parametro").value("id"));
    }

    @Test
    void deveRetornar400QuandoJsonTemTipoInvalido() throws Exception {
        mockMvc.perform(post("/tests/json-type")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idade\":\"abc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("JSON_INVALIDO"))
                .andExpect(jsonPath("$.message").value(startsWith("Formato inválido")));
    }

    @Test
    void deveRetornar400QuandoJsonMalformado() throws Exception {
        mockMvc.perform(post("/tests/json-type")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idade\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(anyOf(is("JSON_MALFORMADO"), is("JSON_INVALIDO"))));
    }

    @Test
    void deveRetornar409QuandoDataIntegrityViolation() throws Exception {
        mockMvc.perform(get("/tests/data-integrity"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("VIOLACAO_INTEGRIDADE"));
    }

    @Test
    void deveRetornar500NoFallback() throws Exception {
        mockMvc.perform(get("/tests/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("ERRO_INTERNO"));
    }

    @RestController
    @RequestMapping("/tests")
    static class DummyController {

        @GetMapping("/not-found")
        public String notFound() {
            throw new LivroNaoEncontradoException(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        }

        @GetMapping("/no-handler")
        public String noHandler() throws NoHandlerFoundException {
            throw new NoHandlerFoundException("GET", "/rota-inexistente", new org.springframework.http.HttpHeaders());
        }

        @GetMapping("/isbn-dup")
        public String isbnDuplicado() {
            throw new IsbnDuplicadoException("9780321125217");
        }

        @PostMapping("/validate")
        public String validate(@RequestBody @Valid DummyValidationRequest request) {
            return request.nome();
        }

        @GetMapping("/type/{id}")
        public String typeMismatch(@PathVariable UUID id) {
            return id.toString();
        }

        @PostMapping("/json-type")
        public String jsonType(@RequestBody DummyNumberRequest request) {
            return String.valueOf(request.idade());
        }

        @GetMapping("/data-integrity")
        public String dataIntegrity() {
            throw new DataIntegrityViolationException("Constraint violation");
        }

        @GetMapping("/unexpected")
        public String unexpected() {
            throw new IllegalStateException("Boom");
        }
    }

    record DummyValidationRequest(@NotBlank String nome) {
    }

    record DummyNumberRequest(Integer idade) {
    }
}
