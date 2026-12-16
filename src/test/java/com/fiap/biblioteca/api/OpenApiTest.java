package com.fiap.biblioteca.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "springdoc.override-with-generic-response=false")
@AutoConfigureMockMvc
class OpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void disponibilizaDocumentacaoDosRecursos() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API Biblioteca"))
                .andExpect(jsonPath("$.paths['/livros'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/livros'].post.responses['200']").doesNotExist())
                .andExpect(jsonPath("$.paths['/livros/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/livros/{id}'].delete.responses['204'].content").doesNotExist())
                .andExpect(jsonPath("$.paths['/usuarios'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/exemplares'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/emprestimos'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/reservas'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/reservas/{id}/retirada'].patch").exists())
                .andExpect(jsonPath("$.paths['/relatorios/livros-mais-emprestados'].get").exists());
    }

    @Test
    void documentaErrosFiltrosEPaginacao() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/livros'].post.responses['400'].$ref")
                        .value("#/components/responses/RequisicaoInvalida"))
                .andExpect(jsonPath("$.paths['/reservas/{id}/retirada'].patch.responses['409'].$ref")
                        .value("#/components/responses/Conflito"))
                .andExpect(jsonPath("$.components.responses.Conflito.content['application/json'].schema.$ref")
                        .value("#/components/schemas/ApiError"))
                .andExpect(jsonPath("$.components.schemas.ApiError.properties.code").exists())
                .andExpect(jsonPath("$.components.schemas.CreateLivroRequest.properties.isbn.example")
                        .value("9780321125217"))
                .andExpect(jsonPath("$.paths['/livros'].get.parameters[?(@.name == 'titulo')]").isNotEmpty())
                .andExpect(jsonPath("$.paths['/livros'].get.parameters[?(@.name == 'page')]").isNotEmpty())
                .andExpect(jsonPath("$.paths['/livros'].get.parameters[?(@.name == 'size')]").isNotEmpty())
                .andExpect(jsonPath("$.paths['/livros'].get.responses['200'].content['*/*'].schema.$ref")
                        .value("#/components/schemas/PagedModelLivroResponse"))
                .andExpect(jsonPath("$.components.schemas.PagedModelLivroResponse.properties.content").exists())
                .andExpect(jsonPath("$.components.schemas.PagedModelLivroResponse.properties.page").exists());
    }

    @Test
    void documentaPaginacaoEmTodasAsListagens() throws Exception {
        String[] listagens = {"/livros", "/usuarios", "/exemplares", "/emprestimos",
                "/reservas", "/usuarios/{id}/reservas"};
        for (String caminho : listagens) {
            String operacao = "$.paths['" + caminho + "'].get";
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(operacao + ".parameters[?(@.name == 'page')]").isNotEmpty())
                    .andExpect(jsonPath(operacao + ".parameters[?(@.name == 'size')]").isNotEmpty())
                    .andExpect(jsonPath(operacao + ".parameters[?(@.name == 'sort')]").isNotEmpty())
                    .andExpect(jsonPath(operacao + ".responses['200'].content['*/*'].schema.$ref").exists());
        }
    }

    @Test
    void respostasDeSucessoMantemOsSchemas() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/livros'].post.responses['201'].content['*/*'].schema.$ref")
                        .value("#/components/schemas/LivroResponse"))
                .andExpect(jsonPath("$.paths['/emprestimos'].post.responses['201'].content['*/*'].schema.$ref")
                        .value("#/components/schemas/EmprestimoResponse"))
                .andExpect(jsonPath("$.paths['/reservas/{id}/retirada'].patch.responses['200'].content['*/*'].schema.$ref")
                        .value("#/components/schemas/EmprestimoResponse"))
                .andExpect(jsonPath("$.paths['/usuarios/{id}'].delete.responses['204'].content").doesNotExist());
    }

    @Test
    void disponibilizaInterfaceSwagger() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
