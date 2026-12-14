package com.fiap.biblioteca.emprestimo.service;

import com.fiap.biblioteca.emprestimo.dto.CreateEmprestimoRequest;
import com.fiap.biblioteca.emprestimo.dto.EmprestimoFiltroRequest;
import com.fiap.biblioteca.emprestimo.dto.EmprestimoResponse;
import com.fiap.biblioteca.emprestimo.entity.Emprestimo;
import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.exception.EmprestimoNaoAtivoException;
import com.fiap.biblioteca.emprestimo.exception.EmprestimoNaoEncontradoException;
import com.fiap.biblioteca.emprestimo.exception.ExemplarIndisponivelException;
import com.fiap.biblioteca.emprestimo.exception.ExemplarNaoEncontradoException;
import com.fiap.biblioteca.emprestimo.exception.UsuarioComEmprestimoAtivoException;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.reserva.service.ReservaService;
import com.fiap.biblioteca.usuario.exception.UsuarioNaoEncontradoException;
import com.fiap.biblioteca.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmprestimoServiceTest {

    @Mock
    private EmprestimoRepository emprestimoRepository;

    @Mock
    private ExemplarRepository exemplarRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ReservaService reservaService;

    @InjectMocks
    private EmprestimoService emprestimoService;

    private UUID usuarioId;
    private UUID livroId;
    private UUID exemplarId;
    private UUID emprestimoId;

    @BeforeEach
    void setUp() {
        usuarioId = UUID.randomUUID();
        livroId = UUID.randomUUID();
        exemplarId = UUID.randomUUID();
        emprestimoId = UUID.randomUUID();
    }

    @Test
    void criarEmprestimoDeveCriarQuandoUsuarioNaoTemAtivoEExemplarDisponivel() {
        CreateEmprestimoRequest request = new CreateEmprestimoRequest(usuarioId, livroId);
        Exemplar exemplar = new Exemplar();
        exemplar.setId(exemplarId);
        exemplar.setStatus(ExemplarStatus.DISPONIVEL);

        when(emprestimoRepository.existsByUsuarioIdAndStatus(usuarioId, EmprestimoStatus.ATIVO)).thenReturn(false);
        when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
        when(exemplarRepository.findFirstByLivroIdAndStatusOrderByCreatedAtAsc(livroId, ExemplarStatus.DISPONIVEL))
                .thenReturn(Optional.of(exemplar));
        when(emprestimoRepository.saveAndFlush(any(Emprestimo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmprestimoResponse response = emprestimoService.criarEmprestimo(request);

        assertEquals(usuarioId, response.usuarioId());
        assertEquals(exemplarId, response.exemplarId());
        assertEquals(EmprestimoStatus.ATIVO, response.status());
        assertNotNull(response.dataEmprestimo());
        assertNotNull(response.dataPrevistaDevolucao());
        verify(exemplarRepository).save(exemplar);
        verify(emprestimoRepository).saveAndFlush(any(Emprestimo.class));
    }

    @Test
    void criarEmprestimoDeveFalharQuandoUsuarioJaTemAtivo() {
        CreateEmprestimoRequest request = new CreateEmprestimoRequest(usuarioId, livroId);
        when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
        when(emprestimoRepository.existsByUsuarioIdAndStatus(usuarioId, EmprestimoStatus.ATIVO)).thenReturn(true);

        assertThrows(UsuarioComEmprestimoAtivoException.class, () -> emprestimoService.criarEmprestimo(request));
        verify(exemplarRepository, never()).findFirstByLivroIdAndStatusOrderByCreatedAtAsc(any(), any());
    }

    @Test
    void criarEmprestimoDeveFalharQuandoNaoHaExemplarDisponivel() {
        CreateEmprestimoRequest request = new CreateEmprestimoRequest(usuarioId, livroId);
        when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
        when(emprestimoRepository.existsByUsuarioIdAndStatus(usuarioId, EmprestimoStatus.ATIVO)).thenReturn(false);
        when(exemplarRepository.findFirstByLivroIdAndStatusOrderByCreatedAtAsc(livroId, ExemplarStatus.DISPONIVEL))
                .thenReturn(Optional.empty());

        assertThrows(ExemplarIndisponivelException.class, () -> emprestimoService.criarEmprestimo(request));
    }

    @Test
    void criarEmprestimoDeveFalharQuandoUsuarioNaoExiste() {
        CreateEmprestimoRequest request = new CreateEmprestimoRequest(usuarioId, livroId);
        when(usuarioRepository.existsById(usuarioId)).thenReturn(false);

        assertThrows(UsuarioNaoEncontradoException.class, () -> emprestimoService.criarEmprestimo(request));
        verify(emprestimoRepository, never()).existsByUsuarioIdAndStatus(any(), any());
    }

    @Test
    void buscarEmprestimoPorIdDeveRetornarQuandoEncontrado() {
        Emprestimo emprestimo = new Emprestimo(usuarioId, exemplarId, LocalDate.now(), LocalDate.now().plusDays(14), EmprestimoStatus.ATIVO);
        when(emprestimoRepository.findById(emprestimoId)).thenReturn(Optional.of(emprestimo));

        EmprestimoResponse response = emprestimoService.buscarEmprestimoPorId(emprestimoId);

        assertEquals(usuarioId, response.usuarioId());
        assertEquals(exemplarId, response.exemplarId());
    }

    @Test
    void buscarEmprestimoPorIdDeveFalharQuandoNaoEncontrado() {
        when(emprestimoRepository.findById(emprestimoId)).thenReturn(Optional.empty());
        assertThrows(EmprestimoNaoEncontradoException.class, () -> emprestimoService.buscarEmprestimoPorId(emprestimoId));
    }

    @Test
    void buscarEmprestimosComFiltroDeveDelegarParaSpecification() {
        EmprestimoFiltroRequest filtro = new EmprestimoFiltroRequest(usuarioId, null, EmprestimoStatus.ATIVO, null, null, null);
        Emprestimo emprestimo = new Emprestimo(usuarioId, exemplarId, LocalDate.now(), LocalDate.now().plusDays(14), EmprestimoStatus.ATIVO);
        when(emprestimoRepository.findAll(any(Specification.class))).thenReturn(List.of(emprestimo));

        List<EmprestimoResponse> resultado = emprestimoService.buscarEmprestimos(filtro);

        assertEquals(1, resultado.size());
        verify(emprestimoRepository).findAll(any(Specification.class));
    }

    @Test
    void devolverEmprestimoDeveEncerrarQuandoAtivo() {
        Emprestimo emprestimo = new Emprestimo(usuarioId, exemplarId, LocalDate.now().minusDays(5), LocalDate.now().plusDays(9), EmprestimoStatus.ATIVO);
        Exemplar exemplar = new Exemplar();
        Livro livro = new Livro();
        livro.setId(livroId);
        exemplar.setId(exemplarId);
        exemplar.setLivro(livro);
        exemplar.setStatus(ExemplarStatus.EMPRESTADO);
        when(emprestimoRepository.findById(emprestimoId)).thenReturn(Optional.of(emprestimo));
        when(exemplarRepository.findById(exemplarId)).thenReturn(Optional.of(exemplar));
        when(reservaService.disponibilizarExemplarParaProximaReserva(livroId, exemplarId)).thenReturn(false);
        when(emprestimoRepository.saveAndFlush(any(Emprestimo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmprestimoResponse response = emprestimoService.devolverEmprestimo(emprestimoId);

        assertEquals(EmprestimoStatus.ENCERRADO, response.status());
        assertNotNull(response.dataDevolucaoEfetiva());
        assertEquals(ExemplarStatus.DISPONIVEL, exemplar.getStatus());
        verify(exemplarRepository).saveAndFlush(exemplar);
    }

    @Test
    void devolverEmprestimoDeveFalharQuandoNaoEncontrado() {
        when(emprestimoRepository.findById(emprestimoId)).thenReturn(Optional.empty());
        assertThrows(EmprestimoNaoEncontradoException.class, () -> emprestimoService.devolverEmprestimo(emprestimoId));
    }

    @Test
    void devolverEmprestimoDeveFalharQuandoNaoAtivo() {
        Emprestimo emprestimo = new Emprestimo(usuarioId, exemplarId, LocalDate.now().minusDays(5), LocalDate.now().plusDays(9), EmprestimoStatus.ENCERRADO);
        when(emprestimoRepository.findById(emprestimoId)).thenReturn(Optional.of(emprestimo));

        assertThrows(EmprestimoNaoAtivoException.class, () -> emprestimoService.devolverEmprestimo(emprestimoId));
    }

    @Test
    void devolverEmprestimoDeveFalharQuandoExemplarNaoEncontrado() {
        Emprestimo emprestimo = new Emprestimo(usuarioId, exemplarId, LocalDate.now().minusDays(5), LocalDate.now().plusDays(9), EmprestimoStatus.ATIVO);
        when(emprestimoRepository.findById(emprestimoId)).thenReturn(Optional.of(emprestimo));
        when(exemplarRepository.findById(exemplarId)).thenReturn(Optional.empty());

        assertThrows(ExemplarNaoEncontradoException.class, () -> emprestimoService.devolverEmprestimo(emprestimoId));
    }
}
