package com.fiap.biblioteca.reserva.controller;

import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import com.fiap.biblioteca.reserva.entity.Reserva;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import com.fiap.biblioteca.reserva.repository.ReservaRepository;
import com.fiap.biblioteca.usuario.entity.Usuario;
import com.fiap.biblioteca.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ExemplarRepository exemplarRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Test
    void listaReservasPaginadas() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuario");
        usuario.setEmail(UUID.randomUUID() + "@example.com");
        usuarioRepository.saveAndFlush(usuario);

        Reserva reserva = new Reserva();
        reserva.setUsuarioId(usuario.getId());
        reserva.setLivroId(UUID.randomUUID());
        reserva.setDataReserva(LocalDate.now(ZoneId.of("America/Sao_Paulo")));
        reserva.setStatus(ReservaStatus.PENDENTE);
        reservaRepository.saveAndFlush(reserva);

        mockMvc.perform(get("/reservas").param("usuarioId", usuario.getId().toString())
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(reserva.getId().toString()))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void confirmarRetiradaCriaEmprestimoEAtualizaReservaEExemplar() throws Exception {
        Livro livro = livroRepository.saveAndFlush(new Livro("Livro", "Autor", UUID.randomUUID().toString()));
        Usuario usuario = new Usuario();
        usuario.setNome("Usuario");
        usuario.setEmail(UUID.randomUUID() + "@example.com");
        usuarioRepository.saveAndFlush(usuario);

        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoTombo(UUID.randomUUID().toString());
        exemplar.setStatus(ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA);
        exemplarRepository.saveAndFlush(exemplar);

        Reserva reserva = new Reserva();
        reserva.setUsuarioId(usuario.getId());
        reserva.setLivroId(livro.getId());
        reserva.setExemplarId(exemplar.getId());
        reserva.setDataReserva(LocalDate.now(ZoneId.of("America/Sao_Paulo")).minusDays(1));
        reserva.setDataExpiracao(LocalDate.now(ZoneId.of("America/Sao_Paulo")).plusDays(2));
        reserva.setStatus(ReservaStatus.DISPONIBILIZADA);
        reservaRepository.saveAndFlush(reserva);

        mockMvc.perform(patch("/reservas/{id}/retirada", reserva.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.usuarioId").value(usuario.getId().toString()))
                .andExpect(jsonPath("$.exemplarId").value(exemplar.getId().toString()))
                .andExpect(jsonPath("$.livroId").value(livro.getId().toString()))
                .andExpect(jsonPath("$.titulo").value(livro.getTitulo()))
                .andExpect(jsonPath("$.autor").value(livro.getAutor()))
                .andExpect(jsonPath("$.status").value(EmprestimoStatus.ATIVO.name()));

        Reserva reservaAtualizada = reservaRepository.findById(reserva.getId()).orElseThrow();
        Exemplar exemplarAtualizado = exemplarRepository.findById(exemplar.getId()).orElseThrow();
        assertEquals(ReservaStatus.CONCLUIDA, reservaAtualizada.getStatus());
        assertNull(reservaAtualizada.getDataExpiracao());
        assertEquals(ExemplarStatus.EMPRESTADO, exemplarAtualizado.getStatus());
        assertTrue(emprestimoRepository.existsByUsuarioIdAndStatus(usuario.getId(), EmprestimoStatus.ATIVO));
    }
}
