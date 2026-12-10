package com.fiap.biblioteca.livro.service;

import com.fiap.biblioteca.livro.dto.CreateLivroRequest;
import com.fiap.biblioteca.livro.dto.LivroResponse;
import com.fiap.biblioteca.livro.dto.UpdateLivroRequest;
import com.fiap.biblioteca.livro.entity.Livro;
import com.fiap.biblioteca.livro.exception.IsbnDuplicadoException;
import com.fiap.biblioteca.livro.exception.LivroNaoEncontradoException;
import com.fiap.biblioteca.livro.repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @Mock
    private LivroRepository livroRepository;

    @InjectMocks
    private LivroService livroService;

    private UUID id;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
    }

    @Test
    void criarDeveSalvarLivroComCamposTrimados() {
        CreateLivroRequest request = new CreateLivroRequest("  DDD  ", "  Eric Evans  ", " 9780321125217  ");
        when(livroRepository.existsByIsbn("9780321125217")).thenReturn(false);
        when(livroRepository.saveAndFlush(any(Livro.class))).thenAnswer(invocation -> {
            Livro livro = invocation.getArgument(0);
            livro.setId(id);
            return livro;
        });

        LivroResponse response = livroService.criar(request);

        ArgumentCaptor<Livro> captor = ArgumentCaptor.forClass(Livro.class);
        verify(livroRepository).saveAndFlush(captor.capture());
        Livro salvo = captor.getValue();

        assertEquals("DDD", salvo.getTitulo());
        assertEquals("Eric Evans", salvo.getAutor());
        assertEquals("9780321125217", salvo.getIsbn());
        assertEquals(id, response.id());
    }

    @Test
    void criarDeveLancarExcecaoQuandoIsbnDuplicado() {
        CreateLivroRequest request = new CreateLivroRequest("DDD", "Eric Evans", "9780321125217");
        when(livroRepository.existsByIsbn("9780321125217")).thenReturn(true);

        assertThrows(IsbnDuplicadoException.class, () -> livroService.criar(request));
        verify(livroRepository, never()).saveAndFlush(any(Livro.class));
    }

    @Test
    void buscarPorIdDeveRetornarLivroQuandoEncontrado() {
        Livro livro = new Livro();
        livro.setId(id);
        livro.setTitulo("DDD");
        livro.setAutor("Eric Evans");
        livro.setIsbn("9780321125217");
        when(livroRepository.findById(id)).thenReturn(Optional.of(livro));

        LivroResponse response = livroService.buscarPorId(id);

        assertEquals(id, response.id());
        assertEquals("DDD", response.titulo());
    }

    @Test
    void buscarPorIdDeveLancarExcecaoQuandoNaoEncontrado() {
        when(livroRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(LivroNaoEncontradoException.class, () -> livroService.buscarPorId(id));
    }

    @Test
    void atualizarDeveAtualizarApenasCamposPreenchidos() {
        Livro livro = new Livro();
        livro.setId(id);
        livro.setTitulo("Titulo Original");
        livro.setAutor("Autor Original");
        livro.setIsbn("9780321125217");

        UpdateLivroRequest request = new UpdateLivroRequest("  Novo Titulo  ", "   ", null);

        when(livroRepository.findById(id)).thenReturn(Optional.of(livro));
        when(livroRepository.saveAndFlush(any(Livro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LivroResponse response = livroService.atualizar(id, request);

        assertEquals("Novo Titulo", response.titulo());
        assertEquals("Autor Original", response.autor());
        assertEquals("9780321125217", response.isbn());
    }

    @Test
    void atualizarDeveLancarExcecaoQuandoLivroNaoExiste() {
        when(livroRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(LivroNaoEncontradoException.class, () -> livroService.atualizar(id, new UpdateLivroRequest("a", "b", null)));
    }

    @Test
    void atualizarDeveLancarExcecaoQuandoIsbnNovoJaExiste() {
        Livro livro = new Livro();
        livro.setId(id);
        livro.setTitulo("Titulo");
        livro.setAutor("Autor");
        livro.setIsbn("9780321125217");
        UpdateLivroRequest request = new UpdateLivroRequest(null, null, "9780132350884");

        when(livroRepository.findById(id)).thenReturn(Optional.of(livro));
        when(livroRepository.existsByIsbn("9780132350884")).thenReturn(true);

        assertThrows(IsbnDuplicadoException.class, () -> livroService.atualizar(id, request));
        verify(livroRepository, never()).saveAndFlush(any(Livro.class));
    }

    @Test
    void deletarDeveLancarExcecaoQuandoNaoExiste() {
        when(livroRepository.existsById(id)).thenReturn(false);

        assertThrows(LivroNaoEncontradoException.class, () -> livroService.deletar(id));
        verify(livroRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    void deletarDeveRemoverQuandoExiste() {
        when(livroRepository.existsById(id)).thenReturn(true);

        livroService.deletar(id);

        verify(livroRepository).deleteById(id);
    }
}
