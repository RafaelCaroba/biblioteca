package com.fiap.biblioteca.usuario.service;

import com.fiap.biblioteca.usuario.dto.CreateUsuarioRequest;
import com.fiap.biblioteca.usuario.dto.UpdateUsuarioRequest;
import com.fiap.biblioteca.usuario.dto.UsuarioResponse;
import com.fiap.biblioteca.usuario.entity.Usuario;
import com.fiap.biblioteca.usuario.exception.EmailDuplicadoException;
import com.fiap.biblioteca.usuario.exception.UsuarioNaoEncontradoException;
import com.fiap.biblioteca.usuario.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private UUID id;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
    }

    @Test
    void criarDeveSalvarUsuarioComNomeEEmailTrimados() {
        CreateUsuarioRequest request = new CreateUsuarioRequest("  Rafa  ", "  rafa@email.com  ");
        when(usuarioRepository.existsByEmail("rafa@email.com")).thenReturn(false);
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(id);
            return usuario;
        });

        UsuarioResponse response = usuarioService.criar(request);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).saveAndFlush(captor.capture());
        Usuario salvo = captor.getValue();

        assertEquals("Rafa", salvo.getNome());
        assertEquals("rafa@email.com", salvo.getEmail());
        assertEquals(id, response.id());
    }

    @Test
    void criarDeveFalharQuandoEmailDuplicado() {
        CreateUsuarioRequest request = new CreateUsuarioRequest("Rafa", "rafa@email.com");
        when(usuarioRepository.existsByEmail("rafa@email.com")).thenReturn(true);

        assertThrows(EmailDuplicadoException.class, () -> usuarioService.criar(request));
        verify(usuarioRepository, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void listarTodosDeveMapearEntidadesParaResponse() {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Rafa");
        usuario.setEmail("rafa@email.com");
        Pageable pageable = PageRequest.of(0, 20);
        when(usuarioRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(usuario), pageable, 1));

        Page<UsuarioResponse> responses = usuarioService.listarTodos(pageable);

        assertEquals(1, responses.getTotalElements());
        assertEquals("Rafa", responses.getContent().getFirst().nome());
    }

    @Test
    void buscarPorIdDeveRetornarQuandoEncontrado() {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Rafa");
        usuario.setEmail("rafa@email.com");
        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));

        UsuarioResponse response = usuarioService.buscarPorId(id);

        assertEquals(id, response.id());
        assertEquals("rafa@email.com", response.email());
    }

    @Test
    void buscarPorIdDeveFalharQuandoNaoEncontrado() {
        when(usuarioRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(UsuarioNaoEncontradoException.class, () -> usuarioService.buscarPorId(id));
    }

    @Test
    void atualizarDeveAtualizarNomeEEmail() {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Antigo");
        usuario.setEmail("antigo@email.com");
        UpdateUsuarioRequest request = new UpdateUsuarioRequest("  Novo Nome  ", "  novo@email.com  ");

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmailAndIdNot("novo@email.com", id)).thenReturn(false);
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioResponse response = usuarioService.atualizar(id, request);

        assertEquals("Novo Nome", response.nome());
        assertEquals("novo@email.com", response.email());
    }

    @Test
    void atualizarDeveFalharQuandoUsuarioNaoExiste() {
        when(usuarioRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(UsuarioNaoEncontradoException.class, () -> usuarioService.atualizar(id, new UpdateUsuarioRequest("Nome", "email@email.com")));
    }

    @Test
    void atualizarDeveFalharQuandoEmailJaExisteEmOutroUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Rafa");
        usuario.setEmail("rafa@email.com");
        UpdateUsuarioRequest request = new UpdateUsuarioRequest("Rafa", "email@email.com");

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmailAndIdNot("email@email.com", id)).thenReturn(true);

        assertThrows(EmailDuplicadoException.class, () -> usuarioService.atualizar(id, request));
    }

    @Test
    void deletarDeveRemoverQuandoExiste() {
        when(usuarioRepository.existsById(id)).thenReturn(true);

        usuarioService.deletar(id);

        verify(usuarioRepository).deleteById(id);
    }

    @Test
    void deletarDeveFalharQuandoNaoExiste() {
        when(usuarioRepository.existsById(id)).thenReturn(false);
        assertThrows(UsuarioNaoEncontradoException.class, () -> usuarioService.deletar(id));
    }
}
