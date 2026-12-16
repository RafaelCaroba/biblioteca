package com.fiap.biblioteca.usuario.controller;

import com.fiap.biblioteca.usuario.dto.CreateUsuarioRequest;
import com.fiap.biblioteca.usuario.dto.UpdateUsuarioRequest;
import com.fiap.biblioteca.usuario.dto.UsuarioResponse;
import com.fiap.biblioteca.reserva.dto.ReservaFiltroRequest;
import com.fiap.biblioteca.reserva.dto.ReservaResponse;
import com.fiap.biblioteca.reserva.service.ReservaService;
import com.fiap.biblioteca.usuario.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuários")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final ReservaService reservaService;

    public UsuarioController(UsuarioService usuarioService, ReservaService reservaService) {
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
    }

    @PostMapping
    @Operation(summary = "Cadastrar usuário", description = "Nome e email são obrigatórios; o email deve ser válido e único. Conflito: EMAIL_DUPLICADO.")
    @ApiResponse(responseCode = "201", description = "Usuário criado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<UsuarioResponse> criarUsuario(@RequestBody @Valid CreateUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.criar(request));
    }

    @GetMapping
    @Operation(summary = "Listar usuários", description = "Ordenação padrão por ID crescente.")
    public ResponseEntity<Page<UsuarioResponse>> listarUsuarios(
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(usuarioService.listarTodos(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID", description = "Erro 404: USUARIO_NAO_ENCONTRADO.")
    @ApiResponse(responseCode = "200", description = "Usuário encontrado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    public ResponseEntity<UsuarioResponse> buscarUsuario(@PathVariable UUID id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário", description = "Informe nome e email válidos. Erros: USUARIO_NAO_ENCONTRADO, EMAIL_DUPLICADO.")
    @ApiResponse(responseCode = "200", description = "Usuário atualizado")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<UsuarioResponse> atualizarUsuario(@PathVariable UUID id, @RequestBody @Valid UpdateUsuarioRequest request) {
        return ResponseEntity.ok(usuarioService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir usuário", description = "Erro 404: USUARIO_NAO_ENCONTRADO. Vínculos existentes podem impedir a exclusão por integridade.")
    @ApiResponse(responseCode = "204", description = "Usuário excluído")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<Void> deletarUsuario(@PathVariable UUID id) {
        usuarioService.deletar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/{id}/reservas")
    @Operation(summary = "Listar reservas de um usuário", description = "Filtra pelo ID informado e retorna página vazia se não houver reservas. Ordenação padrão FIFO.")
    @ApiResponse(responseCode = "200", description = "Página de reservas")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    public ResponseEntity<Page<ReservaResponse>> buscarReservasDoUsuario(
            @PathVariable UUID id,
            @ParameterObject @PageableDefault(size = 20, sort = {"dataReserva", "createdAt", "id"}) Pageable pageable
    ) {
        return ResponseEntity.ok(reservaService.buscarReservas(
                new ReservaFiltroRequest(id, null, null), pageable));
    }
}
