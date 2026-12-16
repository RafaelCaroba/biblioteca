package com.fiap.biblioteca.reserva.controller;

import com.fiap.biblioteca.emprestimo.dto.EmprestimoResponse;
import com.fiap.biblioteca.reserva.dto.CreateReservaRequest;
import com.fiap.biblioteca.reserva.dto.ReservaFiltroRequest;
import com.fiap.biblioteca.reserva.dto.ReservaResponse;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import com.fiap.biblioteca.reserva.service.ReservaService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/reservas")
@Tag(name = "Reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    @Operation(summary = "Criar reserva", description = "Exige usuário e livro existentes, sem exemplar disponível, sem reserva ativa duplicada e sem empréstimo ativo do mesmo livro. A reserva entra na fila como PENDENTE. Ao ser disponibilizada, o prazo de retirada é de três dias corridos, incluindo a data de expiração. Erros: USUARIO_NAO_ENCONTRADO, LIVRO_NAO_ENCONTRADO, RESERVA_DUPLICADA_ATIVA, RESERVA_NAO_PERMITIDA.")
    @ApiResponse(responseCode = "201", description = "Reserva criada")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<ReservaResponse> criarReserva(@RequestBody @Valid CreateReservaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.criarReserva(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar reserva por ID", description = "Erro 404: RESERVA_NAO_ENCONTRADA.")
    @ApiResponse(responseCode = "200", description = "Reserva encontrada")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    public ResponseEntity<ReservaResponse> buscarReservaPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(reservaService.buscarReservaPorId(id));
    }

    @GetMapping
    @Operation(summary = "Listar reservas", description = "Filtra opcionalmente por usuário, livro e status. Ordenação padrão FIFO.")
    @ApiResponse(responseCode = "200", description = "Página de reservas")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    public ResponseEntity<Page<ReservaResponse>> buscarReservas(
            @RequestParam(required = false) UUID usuarioId,
            @RequestParam(required = false) UUID livroId,
            @RequestParam(required = false) ReservaStatus status,
            @ParameterObject @PageableDefault(
                    size = 20,
                    sort = {"dataReserva", "createdAt", "id"},
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        ReservaFiltroRequest filtro = new ReservaFiltroRequest(usuarioId, livroId, status);
        return ResponseEntity.ok(reservaService.buscarReservas(filtro, pageable));
    }

    @PatchMapping("/{id}/cancelamento")
    @Operation(summary = "Cancelar reserva", description = "Permite cancelar reservas PENDENTE ou DISPONIBILIZADA; exemplar associado volta à circulação. Erros: RESERVA_NAO_ENCONTRADA, RESERVA_NAO_CANCELAVEL, RESERVA_NAO_PERMITIDA.")
    @ApiResponse(responseCode = "200", description = "Reserva cancelada")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<ReservaResponse> cancelarReserva(@PathVariable UUID id) {
        return ResponseEntity.ok(reservaService.cancelarReserva(id));
    }

    @PatchMapping("/{id}/retirada")
    @Operation(summary = "Confirmar retirada de reserva", description = "Exige reserva DISPONIBILIZADA dentro do prazo e usuário sem empréstimo ativo. Cria o empréstimo e conclui a reserva na mesma transação. Erros: RESERVA_NAO_ENCONTRADA, USUARIO_NAO_ENCONTRADO, RESERVA_NAO_PERMITIDA, USUARIO_COM_EMPRESTIMO_ATIVO.")
    @ApiResponse(responseCode = "200", description = "Empréstimo criado a partir da reserva")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/RequisicaoInvalida")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<EmprestimoResponse> confirmarRetirada(@PathVariable UUID id) {
        return ResponseEntity.ok(reservaService.confirmarRetirada(id));
    }
}
