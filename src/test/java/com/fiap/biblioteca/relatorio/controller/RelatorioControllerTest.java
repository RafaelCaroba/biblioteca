package com.fiap.biblioteca.relatorio.controller;

import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import com.fiap.biblioteca.usuario.entity.Usuario;
import com.fiap.biblioteca.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RelatorioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private ExemplarRepository exemplarRepository;

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void retornaTop20OrdenadoPorQuantidadeDeEmprestimos() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuario");
        usuario.setEmail(UUID.randomUUID() + "@example.com");
        usuarioRepository.saveAndFlush(usuario);

        for (int i = 0; i < 22; i++) {
            Livro livro = livroRepository.saveAndFlush(new Livro(
                    "Livro " + String.format("%02d", i),
                    "Autor " + i,
                    UUID.randomUUID().toString()
            ));
            int quantidadeEmprestimos = i == 0 ? 2 : 1;
            for (int j = 0; j < quantidadeEmprestimos; j++) {
                Exemplar exemplar = new Exemplar();
                exemplar.setLivro(livro);
                exemplar.setCodigoTombo(UUID.randomUUID().toString());
                exemplar.setStatus(ExemplarStatus.DISPONIVEL);
                exemplarRepository.saveAndFlush(exemplar);
                emprestimoRepository.saveAndFlush(new Emprestimo(
                        usuario.getId(),
                        exemplar.getId(),
                        LocalDate.now().minusDays(20),
                        LocalDate.now().minusDays(6),
                        EmprestimoStatus.ENCERRADO
                ));
            }
        }

        mockMvc.perform(get("/relatorios/livros-mais-emprestados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20))
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Livro 00"))
                .andExpect(jsonPath("$[0].totalEmprestimos").value(2))
                .andExpect(jsonPath("$[1].titulo").value("Livro 01"))
                .andExpect(jsonPath("$[19].posicao").value(20));
    }
}
