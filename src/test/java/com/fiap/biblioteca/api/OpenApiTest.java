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
                .andExpect(jsonPath("$.paths['/livros/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/usuarios'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/exemplares'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/emprestimos'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/reservas'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/reservas/{id}/retirada'].patch").exists())
                .andExpect(jsonPath("$.paths['/relatorios/livros-mais-emprestados'].get").exists());
    }

    @Test
    void disponibilizaInterfaceSwagger() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
