package com.fiap.biblioteca.reserva.service;

import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.dto.EmprestimoResponse;
import com.fiap.biblioteca.emprestimo.exception.UsuarioComEmprestimoAtivoException;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.emprestimo.service.EmprestimoResponseMapper;
import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import com.fiap.biblioteca.reserva.entity.Reserva;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import com.fiap.biblioteca.reserva.dto.CreateReservaRequest;
import com.fiap.biblioteca.reserva.exception.ReservaNaoPermitidaException;
import com.fiap.biblioteca.reserva.repository.ReservaRepository;
import com.fiap.biblioteca.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private LivroRepository livroRepository;

    @Mock
    private EmprestimoRepository emprestimoRepository;

    @Mock
    private EmprestimoResponseMapper emprestimoResponseMapper;

    @Mock
    private ExemplarRepository exemplarRepository;

    @InjectMocks
    private ReservaService reservaService;

    private UUID reservaId;
    private UUID usuarioId;
    private UUID livroId;
    private UUID exemplarId;
    private Reserva reserva;
    private Exemplar exemplar;

    @BeforeEach
    void setUp() {
        reservaId = UUID.randomUUID();
        usuarioId = UUID.randomUUID();
        livroId = UUID.randomUUID();
        exemplarId = UUID.randomUUID();

        reserva = new Reserva();
        reserva.setId(reservaId);
        reserva.setUsuarioId(usuarioId);
        reserva.setLivroId(livroId);
        reserva.setExemplarId(exemplarId);
        reserva.setStatus(ReservaStatus.DISPONIBILIZADA);
        reserva.setDataExpiracao(LocalDate.now(ZoneId.of("America/Sao_Paulo")).plusDays(3));

        Livro livro = new Livro();
        livro.setId(livroId);
        exemplar = new Exemplar();
        exemplar.setId(exemplarId);
        exemplar.setLivro(livro);
        exemplar.setStatus(ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA);
    }

    @Test
    void confirmarRetiradaCriaEmprestimoEConcluiReserva() {
        when(reservaRepository.findByIdForUpdate(reservaId)).thenReturn(Optional.of(reserva));
        when(exemplarRepository.findByIdForUpdate(exemplarId)).thenReturn(Optional.of(exemplar));
        when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
        when(emprestimoRepository.existsByUsuarioIdAndStatus(usuarioId, EmprestimoStatus.ATIVO)).thenReturn(false);
        when(emprestimoRepository.existsByExemplarIdAndStatus(exemplarId, EmprestimoStatus.ATIVO)).thenReturn(false);
        when(emprestimoRepository.saveAndFlush(any(Emprestimo.class))).thenAnswer(invocation -> {
            Emprestimo emprestimo = invocation.getArgument(0);
            emprestimo.setId(UUID.randomUUID());
            return emprestimo;
        });
        when(emprestimoResponseMapper.toResponse(any(Emprestimo.class)))
                .thenAnswer(invocation -> responseFor(invocation.getArgument(0)));

        var response = reservaService.confirmarRetirada(reservaId);

        assertNotNull(response.id());
        assertEquals(usuarioId, response.usuarioId());
        assertEquals(exemplarId, response.exemplarId());
        assertEquals(EmprestimoStatus.ATIVO, response.status());
        assertEquals(response.dataEmprestimo().plusDays(14), response.dataPrevistaDevolucao());
        assertEquals(ReservaStatus.CONCLUIDA, reserva.getStatus());
        assertNull(reserva.getDataExpiracao());
        assertEquals(ExemplarStatus.EMPRESTADO, exemplar.getStatus());
        verify(exemplarRepository).saveAndFlush(exemplar);
        verify(reservaRepository).saveAndFlush(reserva);
    }

    @Test
    void confirmarRetiradaRejeitaReservaQueNaoFoiDisponibilizada() {
        reserva.setStatus(ReservaStatus.PENDENTE);
        when(reservaRepository.findByIdForUpdate(reservaId)).thenReturn(Optional.of(reserva));

        assertThrows(ReservaNaoPermitidaException.class, () -> reservaService.confirmarRetirada(reservaId));
        verify(exemplarRepository, never()).findByIdForUpdate(any());
        verify(emprestimoRepository, never()).saveAndFlush(any());
    }

    @Test
    void confirmarRetiradaRejeitaPrazoExpirado() {
        reserva.setDataExpiracao(LocalDate.now(ZoneId.of("America/Sao_Paulo")).minusDays(1));
        when(reservaRepository.findByIdForUpdate(reservaId)).thenReturn(Optional.of(reserva));

        assertThrows(ReservaNaoPermitidaException.class, () -> reservaService.confirmarRetirada(reservaId));
        verify(exemplarRepository, never()).findByIdForUpdate(any());
        verify(emprestimoRepository, never()).saveAndFlush(any());
    }

    @Test
    void confirmarRetiradaRejeitaUsuarioComEmprestimoAtivo() {
        when(reservaRepository.findByIdForUpdate(reservaId)).thenReturn(Optional.of(reserva));
        when(exemplarRepository.findByIdForUpdate(exemplarId)).thenReturn(Optional.of(exemplar));
        when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
        when(emprestimoRepository.existsByUsuarioIdAndStatus(usuarioId, EmprestimoStatus.ATIVO)).thenReturn(true);
        when(emprestimoRepository.existsByExemplarIdAndStatus(exemplarId, EmprestimoStatus.ATIVO)).thenReturn(false);

        assertThrows(UsuarioComEmprestimoAtivoException.class, () -> reservaService.confirmarRetirada(reservaId));
        verify(emprestimoRepository, never()).saveAndFlush(any());
    }

    @Test
    void criarReservaVerificaEmprestimoAtivoDoMesmoLivro() {
        Livro livro = new Livro();
        livro.setId(livroId);
        when(livroRepository.findByIdForUpdate(livroId)).thenReturn(Optional.of(livro));
        when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
        when(livroRepository.existsById(livroId)).thenReturn(true);
        when(emprestimoRepository.existsByUsuarioIdAndLivroIdAndStatus(
                usuarioId, livroId, EmprestimoStatus.ATIVO)).thenReturn(false);
        when(exemplarRepository.existsByLivroIdAndStatus(livroId, ExemplarStatus.DISPONIVEL)).thenReturn(false);
        when(reservaRepository.existsByUsuarioIdAndLivroIdAndStatusIn(
                usuarioId, livroId, java.util.Set.of(ReservaStatus.PENDENTE, ReservaStatus.DISPONIBILIZADA)))
                .thenReturn(false);
        when(reservaRepository.saveAndFlush(any(Reserva.class))).thenAnswer(invocation -> {
            Reserva salva = invocation.getArgument(0);
            salva.setId(reservaId);
            return salva;
        });

        var response = reservaService.criarReserva(new CreateReservaRequest(usuarioId, livroId));

        assertEquals(reservaId, response.id());
        assertEquals(ReservaStatus.PENDENTE, response.status());
        verify(emprestimoRepository).existsByUsuarioIdAndLivroIdAndStatus(
                usuarioId, livroId, EmprestimoStatus.ATIVO);
    }

    @Test
    void criarReservaRejeitaQuandoUsuarioJaTemEmprestimoDoMesmoLivro() {
        Livro livro = new Livro();
        livro.setId(livroId);
        when(livroRepository.findByIdForUpdate(livroId)).thenReturn(Optional.of(livro));
        when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
        when(livroRepository.existsById(livroId)).thenReturn(true);
        when(emprestimoRepository.existsByUsuarioIdAndLivroIdAndStatus(
                usuarioId, livroId, EmprestimoStatus.ATIVO)).thenReturn(true);

        assertThrows(ReservaNaoPermitidaException.class,
                () -> reservaService.criarReserva(new CreateReservaRequest(usuarioId, livroId)));
        verify(reservaRepository, never()).saveAndFlush(any());
    }

    private EmprestimoResponse responseFor(Emprestimo emprestimo) {
        return new EmprestimoResponse(
                emprestimo.getId(),
                emprestimo.getUsuarioId(),
                emprestimo.getExemplarId(),
                livroId,
                "Livro",
                "Autor",
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucaoEfetiva(),
                emprestimo.getStatus(),
                null,
                null
        );
    }
}
