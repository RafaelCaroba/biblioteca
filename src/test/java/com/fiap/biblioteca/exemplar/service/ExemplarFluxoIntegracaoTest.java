package com.fiap.biblioteca.exemplar.service;

import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.emprestimo.service.EmprestimoService;
import com.fiap.biblioteca.reserva.dto.CreateReservaRequest;
import com.fiap.biblioteca.exemplar.dto.CreateExemplarRequest;
import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.exception.ExemplarOperacaoNaoPermitidaException;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import com.fiap.biblioteca.reserva.entity.Reserva;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import com.fiap.biblioteca.reserva.repository.ReservaRepository;
import com.fiap.biblioteca.reserva.service.ReservaService;
import com.fiap.biblioteca.reserva.exception.ReservaNaoPermitidaException;
import com.fiap.biblioteca.usuario.entity.Usuario;
import com.fiap.biblioteca.usuario.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ExemplarFluxoIntegracaoTest {
    @Autowired ExemplarService exemplarService;
    @Autowired EmprestimoService emprestimoService;
    @Autowired ReservaService reservaService;
    @Autowired LivroRepository livroRepository;
    @Autowired ExemplarRepository exemplarRepository;
    @Autowired EmprestimoRepository emprestimoRepository;
    @Autowired ReservaRepository reservaRepository;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired EntityManager entityManager;

    @Test
    void exemplarNovoEOferecidoSomenteAPrimeiraReservaPendente() {
        Livro livro = criarLivro();
        Reserva primeira = criarReserva(livro, LocalDate.now().minusDays(2));
        Reserva segunda = criarReserva(livro, LocalDate.now().minusDays(1));

        var response = exemplarService.criar(new CreateExemplarRequest(livro.getId(), "novo-" + UUID.randomUUID()));
        entityManager.flush();
        entityManager.clear();

        Exemplar salvo = exemplarRepository.findById(response.id()).orElseThrow();
        Reserva atendida = reservaRepository.findById(primeira.getId()).orElseThrow();
        Reserva aguardando = reservaRepository.findById(segunda.getId()).orElseThrow();
        assertEquals(ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA, salvo.getStatus());
        assertEquals(ReservaStatus.DISPONIBILIZADA, atendida.getStatus());
        assertEquals(salvo.getId(), atendida.getExemplarId());
        assertNotNull(atendida.getDataExpiracao());
        assertEquals(ReservaStatus.PENDENTE, aguardando.getStatus());
        assertNull(aguardando.getExemplarId());
    }

    @Test
    void devolucaoOfereceExemplarAPrimeiraReservaDepoisDeEncerrarEmprestimo() {
        Livro livro = criarLivro();
        Exemplar exemplar = criarExemplar(livro, ExemplarStatus.EMPRESTADO);
        Emprestimo emprestimo = emprestimoRepository.saveAndFlush(new Emprestimo(UUID.randomUUID(), exemplar.getId(),
                LocalDate.now().minusDays(2), LocalDate.now().plusDays(12), EmprestimoStatus.ATIVO));
        Reserva primeira = criarReserva(livro, LocalDate.now().minusDays(2));
        Reserva segunda = criarReserva(livro, LocalDate.now().minusDays(1));

        emprestimoService.devolverEmprestimo(emprestimo.getId());
        entityManager.flush();
        entityManager.clear();

        assertEquals(EmprestimoStatus.ENCERRADO, emprestimoRepository.findById(emprestimo.getId()).orElseThrow().getStatus());
        assertEquals(ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA, exemplarRepository.findById(exemplar.getId()).orElseThrow().getStatus());
        Reserva atendida = reservaRepository.findById(primeira.getId()).orElseThrow();
        assertEquals(ReservaStatus.DISPONIBILIZADA, atendida.getStatus());
        assertEquals(exemplar.getId(), atendida.getExemplarId());
        assertEquals(ReservaStatus.PENDENTE, reservaRepository.findById(segunda.getId()).orElseThrow().getStatus());
    }

    @Test
    void devolucaoSemFilaDisponibilizaMasExemplarPerdidoNuncaVoltaACircular() {
        Livro livro = criarLivro();
        Exemplar normal = criarExemplar(livro, ExemplarStatus.EMPRESTADO);
        Exemplar perdido = criarExemplar(livro, ExemplarStatus.PERDIDO);
        Emprestimo emprestimoNormal = emprestimoRepository.saveAndFlush(new Emprestimo(UUID.randomUUID(), normal.getId(),
                LocalDate.now(), LocalDate.now().plusDays(14), EmprestimoStatus.ATIVO));
        Emprestimo emprestimoPerdido = emprestimoRepository.saveAndFlush(new Emprestimo(UUID.randomUUID(), perdido.getId(),
                LocalDate.now(), LocalDate.now().plusDays(14), EmprestimoStatus.ATIVO));

        emprestimoService.devolverEmprestimo(emprestimoNormal.getId());
        emprestimoService.devolverEmprestimo(emprestimoPerdido.getId());
        entityManager.flush();
        entityManager.clear();

        assertEquals(ExemplarStatus.DISPONIVEL, exemplarRepository.findById(normal.getId()).orElseThrow().getStatus());
        assertEquals(ExemplarStatus.PERDIDO, exemplarRepository.findById(perdido.getId()).orElseThrow().getStatus());
    }

    @Test
    void retiradaBloqueiaVinculosAtivosComStatusInconsistente() {
        Livro livro = criarLivro();
        Exemplar emprestado = criarExemplar(livro, ExemplarStatus.DISPONIVEL);
        Exemplar reservado = criarExemplar(livro, ExemplarStatus.DISPONIVEL);
        emprestimoRepository.saveAndFlush(new Emprestimo(UUID.randomUUID(), emprestado.getId(),
                LocalDate.now(), LocalDate.now().plusDays(14), EmprestimoStatus.ATIVO));
        Reserva reserva = criarReserva(livro, LocalDate.now());
        reserva.setExemplarId(reservado.getId());
        reserva.setStatus(ReservaStatus.DISPONIBILIZADA);
        reservaRepository.saveAndFlush(reserva);
        entityManager.clear();

        assertThrows(ExemplarOperacaoNaoPermitidaException.class, () -> exemplarService.baixar(emprestado.getId()));
        assertThrows(ExemplarOperacaoNaoPermitidaException.class, () -> exemplarService.baixar(reservado.getId()));
        entityManager.clear();
        assertEquals(ExemplarStatus.DISPONIVEL, exemplarRepository.findById(emprestado.getId()).orElseThrow().getStatus());
        assertEquals(ExemplarStatus.DISPONIVEL, exemplarRepository.findById(reservado.getId()).orElseThrow().getStatus());
    }

    @Test
    void circulacaoNaoOferecePerdidoMesmoComReservaPendente() {
        Livro livro = criarLivro();
        Exemplar perdido = criarExemplar(livro, ExemplarStatus.PERDIDO);
        Reserva reserva = criarReserva(livro, LocalDate.now());
        reservaService.devolverExemplarParaCirculacao(perdido);
        entityManager.flush();
        entityManager.clear();
        assertEquals(ExemplarStatus.PERDIDO, exemplarRepository.findById(perdido.getId()).orElseThrow().getStatus());
        assertEquals(ReservaStatus.PENDENTE, reservaRepository.findById(reserva.getId()).orElseThrow().getStatus());
    }

    @Test
    void expiracaoEncaminhaExemplarParaProximaReservaPendente() {
        Livro livro = criarLivro();
        Exemplar exemplar = criarExemplar(livro, ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA);
        Reserva vencida = criarReserva(livro, LocalDate.now().minusDays(5));
        vencida.setExemplarId(exemplar.getId());
        vencida.setDataExpiracao(LocalDate.now().minusDays(1));
        vencida.setStatus(ReservaStatus.DISPONIBILIZADA);
        reservaRepository.saveAndFlush(vencida);
        Reserva proxima = criarReserva(livro, LocalDate.now().minusDays(3));
        Reserva posterior = criarReserva(livro, LocalDate.now().minusDays(2));

        int expiradas = reservaService.expirarReservasVencidas();
        entityManager.flush();
        entityManager.clear();

        Reserva reservaExpirada = reservaRepository.findById(vencida.getId()).orElseThrow();
        Reserva reservaAtendida = reservaRepository.findById(proxima.getId()).orElseThrow();
        Reserva reservaPendente = reservaRepository.findById(posterior.getId()).orElseThrow();
        assertEquals(1, expiradas);
        assertEquals(ReservaStatus.EXPIRADA, reservaExpirada.getStatus());
        assertNull(reservaExpirada.getDataExpiracao());
        assertEquals(ReservaStatus.DISPONIBILIZADA, reservaAtendida.getStatus());
        assertEquals(exemplar.getId(), reservaAtendida.getExemplarId());
        assertEquals(ReservaStatus.PENDENTE, reservaPendente.getStatus());
        assertEquals(ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA,
                exemplarRepository.findById(exemplar.getId()).orElseThrow().getStatus());
    }

    @Test
    void expiracaoSemFilaDeixaExemplarDisponivel() {
        Livro livro = criarLivro();
        Exemplar exemplar = criarExemplar(livro, ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA);
        Reserva vencida = criarReserva(livro, LocalDate.now().minusDays(5));
        vencida.setExemplarId(exemplar.getId());
        vencida.setDataExpiracao(LocalDate.now().minusDays(1));
        vencida.setStatus(ReservaStatus.DISPONIBILIZADA);
        reservaRepository.saveAndFlush(vencida);

        assertEquals(1, reservaService.expirarReservasVencidas());
        entityManager.flush();
        entityManager.clear();

        assertEquals(ReservaStatus.EXPIRADA, reservaRepository.findById(vencida.getId()).orElseThrow().getStatus());
        assertEquals(ExemplarStatus.DISPONIVEL, exemplarRepository.findById(exemplar.getId()).orElseThrow().getStatus());
    }

    @Test
    void usuarioComEmprestimoAtivoSoPodeReservarOutroLivro() {
        Livro livroEmprestado = criarLivro();
        Livro outroLivro = criarLivro();
        Usuario usuario = new Usuario();
        usuario.setNome("Usuario");
        usuario.setEmail(UUID.randomUUID() + "@example.com");
        usuarioRepository.saveAndFlush(usuario);
        Exemplar exemplarEmprestado = criarExemplar(livroEmprestado, ExemplarStatus.EMPRESTADO);
        emprestimoRepository.saveAndFlush(new Emprestimo(usuario.getId(), exemplarEmprestado.getId(),
                LocalDate.now(), LocalDate.now().plusDays(14), EmprestimoStatus.ATIVO));

        assertTrue(emprestimoRepository.existsByUsuarioIdAndLivroIdAndStatus(
                usuario.getId(), livroEmprestado.getId(), EmprestimoStatus.ATIVO));
        assertFalse(emprestimoRepository.existsByUsuarioIdAndLivroIdAndStatus(
                usuario.getId(), outroLivro.getId(), EmprestimoStatus.ATIVO));

        var reserva = reservaService.criarReserva(new CreateReservaRequest(usuario.getId(), outroLivro.getId()));

        assertEquals(ReservaStatus.PENDENTE, reserva.status());
        assertThrows(ReservaNaoPermitidaException.class,
                () -> reservaService.criarReserva(new CreateReservaRequest(usuario.getId(), livroEmprestado.getId())));
    }

    private Livro criarLivro() {
        return livroRepository.saveAndFlush(new Livro("Livro", "Autor", UUID.randomUUID().toString()));
    }

    private Exemplar criarExemplar(Livro livro, ExemplarStatus status) {
        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoTombo(UUID.randomUUID().toString());
        exemplar.setStatus(status);
        return exemplarRepository.saveAndFlush(exemplar);
    }

    private Reserva criarReserva(Livro livro, LocalDate data) {
        Reserva reserva = new Reserva();
        reserva.setUsuarioId(UUID.randomUUID());
        reserva.setLivroId(livro.getId());
        reserva.setDataReserva(data);
        reserva.setStatus(ReservaStatus.PENDENTE);
        return reservaRepository.saveAndFlush(reserva);
    }
}
