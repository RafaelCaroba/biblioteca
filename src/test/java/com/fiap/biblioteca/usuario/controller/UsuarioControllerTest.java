package com.fiap.biblioteca.usuario.controller;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Test
    void listaUsuariosPaginados() throws Exception {
        Usuario usuario = salvarUsuario();

        mockMvc.perform(get("/usuarios").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(usuario.getId().toString()))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void listaTodasAsReservasDoUsuarioEmPaginas() throws Exception {
        Usuario usuario = salvarUsuario();
        salvarReserva(usuario.getId());
        salvarReserva(usuario.getId());

        mockMvc.perform(get("/usuarios/{id}/reservas", usuario.getId())
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].usuarioId").value(usuario.getId().toString()))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }

    private Usuario salvarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuario de teste");
        usuario.setEmail(UUID.randomUUID() + "@example.com");
        return usuarioRepository.saveAndFlush(usuario);
    }

    private void salvarReserva(UUID usuarioId) {
        Reserva reserva = new Reserva();
        reserva.setUsuarioId(usuarioId);
        reserva.setLivroId(UUID.randomUUID());
        reserva.setDataReserva(LocalDate.now(ZoneId.of("America/Sao_Paulo")));
        reserva.setStatus(ReservaStatus.PENDENTE);
        reservaRepository.saveAndFlush(reserva);
    }
}
