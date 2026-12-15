package com.fiap.biblioteca.usuario.service;

import com.fiap.biblioteca.usuario.dto.CreateUsuarioRequest;
import com.fiap.biblioteca.usuario.dto.UpdateUsuarioRequest;
import com.fiap.biblioteca.usuario.dto.UsuarioResponse;
import com.fiap.biblioteca.usuario.entity.Usuario;
import com.fiap.biblioteca.usuario.exception.EmailDuplicadoException;
import com.fiap.biblioteca.usuario.exception.UsuarioNaoEncontradoException;
import com.fiap.biblioteca.usuario.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public UsuarioResponse criar(CreateUsuarioRequest request) {
        String email = request.email().trim();

        if (usuarioRepository.existsByEmail(email)) {
            throw new EmailDuplicadoException(email);
        }

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);

        usuarioRepository.saveAndFlush(usuario);
        return UsuarioResponse.fromEntity(usuario);
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listarTodos(Pageable pageable) {
        return usuarioRepository.findAll(pageable).map(UsuarioResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(UUID id) {
        return usuarioRepository.findById(id)
                .map(UsuarioResponse::fromEntity)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(id));
    }

    @Transactional
    public UsuarioResponse atualizar(UUID id, UpdateUsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(id));

        String email = request.email().trim();
        if (usuarioRepository.existsByEmailAndIdNot(email, id)) {
            throw new EmailDuplicadoException(email);
        }

        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);

        usuarioRepository.saveAndFlush(usuario);
        return UsuarioResponse.fromEntity(usuario);
    }

    @Transactional
    public void deletar(UUID id) {
        if (!usuarioRepository.existsById(id)) {
            throw new UsuarioNaoEncontradoException(id);
        }
        usuarioRepository.deleteById(id);
    }
}
