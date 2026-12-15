package com.fiap.biblioteca.exemplar.service;

import com.fiap.biblioteca.emprestimo.entity.EmprestimoStatus;
import com.fiap.biblioteca.emprestimo.exception.ExemplarNaoEncontradoException;
import com.fiap.biblioteca.emprestimo.repository.EmprestimoRepository;
import com.fiap.biblioteca.exemplar.dto.CreateExemplarRequest;
import com.fiap.biblioteca.exemplar.dto.UpdateExemplarRequest;
import com.fiap.biblioteca.exemplar.entity.Exemplar;
import com.fiap.biblioteca.exemplar.entity.ExemplarStatus;
import com.fiap.biblioteca.exemplar.exception.CodigoTomboDuplicadoException;
import com.fiap.biblioteca.exemplar.exception.ExemplarOperacaoNaoPermitidaException;
import com.fiap.biblioteca.exemplar.repository.ExemplarRepository;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.exception.LivroNaoEncontradoException;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import com.fiap.biblioteca.reserva.repository.ReservaRepository;
import com.fiap.biblioteca.reserva.service.ReservaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExemplarServiceTest {
    @Mock ExemplarRepository exemplarRepository;
    @Mock LivroRepository livroRepository;
    @Mock EmprestimoRepository emprestimoRepository;
    @Mock ReservaRepository reservaRepository;
    @Mock ReservaService reservaService;
    @InjectMocks ExemplarService service;

    private UUID id;
    private UUID livroId;
    private Livro livro;
    private Exemplar exemplar;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        livroId = UUID.randomUUID();
        livro = new Livro();
        livro.setId(livroId);
        exemplar = new Exemplar();
        exemplar.setId(id);
        exemplar.setLivro(livro);
        exemplar.setCodigoTombo("T001");
        exemplar.setStatus(ExemplarStatus.DISPONIVEL);
    }

    @Test
    void criarPersisteAntesDeOferecerExemplarPorId() {
        AtomicReference<Exemplar> salvo = new AtomicReference<>();
        when(livroRepository.findByIdForUpdate(livroId)).thenReturn(Optional.of(livro));
        when(exemplarRepository.saveAndFlush(any(Exemplar.class))).thenAnswer(invocation -> {
            Exemplar novo = invocation.getArgument(0);
            novo.setId(id);
            salvo.set(novo);
            return novo;
        });
        doAnswer(invocation -> {
            salvo.get().setStatus(ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA);
            return true;
        }).when(reservaService).disponibilizarExemplarParaProximaReserva(livroId, id);

        var response = service.criar(new CreateExemplarRequest(livroId, " T001 "));

        assertEquals(id, response.id());
        assertEquals("T001", response.codigoTombo());
        assertEquals(ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA, response.status());
        InOrder ordem = inOrder(exemplarRepository, reservaService);
        ordem.verify(exemplarRepository).saveAndFlush(any(Exemplar.class));
        ordem.verify(reservaService).disponibilizarExemplarParaProximaReserva(livroId, id);
    }

    @Test
    void criarSemReservaMantemDisponivel() {
        when(livroRepository.findByIdForUpdate(livroId)).thenReturn(Optional.of(livro));
        doAnswer(invocation -> { ((Exemplar) invocation.getArgument(0)).setId(id); return invocation.getArgument(0); })
                .when(exemplarRepository).saveAndFlush(any(Exemplar.class));
        assertEquals(ExemplarStatus.DISPONIVEL, service.criar(new CreateExemplarRequest(livroId, "T001")).status());
        verify(reservaService).disponibilizarExemplarParaProximaReserva(livroId, id);
    }

    @Test
    void criarRejeitaLivroInexistenteOuTomboDuplicado() {
        when(livroRepository.findByIdForUpdate(livroId)).thenReturn(Optional.empty(), Optional.of(livro));
        assertThrows(LivroNaoEncontradoException.class, () -> service.criar(new CreateExemplarRequest(livroId, "T001")));
        when(exemplarRepository.existsByCodigoTombo("T001")).thenReturn(true);
        assertThrows(CodigoTomboDuplicadoException.class, () -> service.criar(new CreateExemplarRequest(livroId, " T001 ")));
        verify(exemplarRepository, never()).saveAndFlush(any());
        verifyNoInteractions(reservaService);
    }

    @Test
    void buscarEListarIncluemExemplarRetirado() {
        exemplar.setStatus(ExemplarStatus.BAIXADO);
        when(exemplarRepository.findById(id)).thenReturn(Optional.of(exemplar));
        Pageable pageable = PageRequest.of(0, 20);
        when(exemplarRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(exemplar), pageable, 1));
        assertEquals(ExemplarStatus.BAIXADO, service.buscarPorId(id).status());
        assertEquals(id, service.listarTodos(pageable).getContent().getFirst().id());
        assertThrows(ExemplarNaoEncontradoException.class, () -> service.buscarPorId(UUID.randomUUID()));
    }

    @Test
    void baixarAlteraStatusSemExcluir() {
        when(exemplarRepository.findByIdForUpdate(id)).thenReturn(Optional.of(exemplar));
        assertEquals(ExemplarStatus.BAIXADO, service.baixar(id).status());
        verify(exemplarRepository).saveAndFlush(exemplar);
        verify(exemplarRepository, never()).delete(any(Exemplar.class));
        verify(exemplarRepository, never()).deleteById(any());
    }

    @Test
    void retirarRejeitaEmprestimoAtivoMesmoComStatusDisponivel() {
        when(exemplarRepository.findByIdForUpdate(id)).thenReturn(Optional.of(exemplar));
        when(emprestimoRepository.existsByExemplarIdAndStatus(id, EmprestimoStatus.ATIVO)).thenReturn(true);
        assertThrows(ExemplarOperacaoNaoPermitidaException.class, () -> service.baixar(id));
        assertEquals(ExemplarStatus.DISPONIVEL, exemplar.getStatus());
        verify(exemplarRepository, never()).saveAndFlush(any());
    }

    @Test
    void retirarRejeitaReservaAtivaMesmoComStatusDisponivel() {
        when(exemplarRepository.findByIdForUpdate(id)).thenReturn(Optional.of(exemplar));
        when(reservaRepository.existsByExemplarIdAndStatusIn(id, Set.of(ReservaStatus.PENDENTE, ReservaStatus.DISPONIBILIZADA))).thenReturn(true);
        assertThrows(ExemplarOperacaoNaoPermitidaException.class, () -> service.baixar(id));
        assertEquals(ExemplarStatus.DISPONIVEL, exemplar.getStatus());
        verify(exemplarRepository, never()).saveAndFlush(any());
    }

    @Test
    void retirarRejeitaStatusEmprestadoOuReservadoMesmoSemRegistros() {
        when(exemplarRepository.findByIdForUpdate(id)).thenReturn(Optional.of(exemplar));
        for (ExemplarStatus status : List.of(ExemplarStatus.EMPRESTADO, ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA)) {
            exemplar.setStatus(status);
            assertThrows(ExemplarOperacaoNaoPermitidaException.class, () -> service.baixar(id));
            assertEquals(status, exemplar.getStatus());
        }
        verify(exemplarRepository, never()).saveAndFlush(any());
    }

    @Test
    void atualizarRejeitaMudancaArbitrariaDeStatusInclusivePerdidoParaDisponivel() {
        when(exemplarRepository.findByIdForUpdate(id)).thenReturn(Optional.of(exemplar));
        for (ExemplarStatus origem : ExemplarStatus.values()) {
            exemplar.setStatus(origem);
            for (ExemplarStatus destino : ExemplarStatus.values()) {
                if (origem != destino) {
                    assertThrows(ExemplarOperacaoNaoPermitidaException.class,
                            () -> service.atualizar(id, new UpdateExemplarRequest(null, null, destino)));
                    assertEquals(origem, exemplar.getStatus());
                }
            }
        }
        verify(exemplarRepository, never()).saveAndFlush(any());
    }

    @Test
    void atualizarCodigoMantemStatusERejeitaDuplicata() {
        when(exemplarRepository.findByIdForUpdate(id)).thenReturn(Optional.of(exemplar));
        assertEquals("T002", service.atualizar(id, new UpdateExemplarRequest(null, " T002 ", null)).codigoTombo());
        when(exemplarRepository.existsByCodigoTomboAndIdNot("T003", id)).thenReturn(true);
        assertThrows(CodigoTomboDuplicadoException.class,
                () -> service.atualizar(id, new UpdateExemplarRequest(null, " T003 ", null)));
        assertEquals("T002", exemplar.getCodigoTombo());
        assertEquals(ExemplarStatus.DISPONIVEL, exemplar.getStatus());
    }

    @Test
    void trocarLivroRejeitaStatusIndisponivelEHistoricoMesmoSeDisponivel() {
        UUID outroLivro = UUID.randomUUID();
        Livro outro = new Livro();
        outro.setId(outroLivro);
        when(exemplarRepository.findByIdForUpdate(id)).thenReturn(Optional.of(exemplar));
        when(livroRepository.findByIdForUpdate(livroId)).thenReturn(Optional.of(livro));
        when(livroRepository.findByIdForUpdate(outroLivro)).thenReturn(Optional.of(outro));
        UpdateExemplarRequest request = new UpdateExemplarRequest(outroLivro, null, null);
        for (ExemplarStatus status : List.of(ExemplarStatus.EMPRESTADO, ExemplarStatus.RESERVADO_AGUARDANDO_RETIRADA, ExemplarStatus.PERDIDO, ExemplarStatus.BAIXADO)) {
            exemplar.setStatus(status);
            assertThrows(ExemplarOperacaoNaoPermitidaException.class, () -> service.atualizar(id, request));
        }
        exemplar.setStatus(ExemplarStatus.DISPONIVEL);
        when(emprestimoRepository.existsByExemplarId(id)).thenReturn(true, false);
        when(reservaRepository.existsByExemplarId(id)).thenReturn(true);
        assertThrows(ExemplarOperacaoNaoPermitidaException.class, () -> service.atualizar(id, request));
        assertThrows(ExemplarOperacaoNaoPermitidaException.class, () -> service.atualizar(id, request));
        assertEquals(livroId, exemplar.getLivro().getId());
        verify(exemplarRepository, never()).saveAndFlush(any());
    }

    @Test
    void trocarLivroSemHistoricoOfereceExemplarAFilaDoNovoLivro() {
        UUID outroId = UUID.randomUUID();
        Livro outro = new Livro();
        outro.setId(outroId);
        when(exemplarRepository.findByIdForUpdate(id)).thenReturn(Optional.of(exemplar));
        when(livroRepository.findByIdForUpdate(livroId)).thenReturn(Optional.of(livro));
        when(livroRepository.findByIdForUpdate(outroId)).thenReturn(Optional.of(outro));
        service.atualizar(id, new UpdateExemplarRequest(outroId, null, null));
        assertEquals(outroId, exemplar.getLivro().getId());
        verify(reservaService).disponibilizarExemplarParaProximaReserva(outroId, id);
    }
}
