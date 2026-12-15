package com.fiap.biblioteca.reserva.controller;

import com.fiap.biblioteca.emprestimo.dto.EmprestimoResponse;
import com.fiap.biblioteca.reserva.dto.CreateReservaRequest;
import com.fiap.biblioteca.reserva.dto.ReservaFiltroRequest;
import com.fiap.biblioteca.reserva.dto.ReservaResponse;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import com.fiap.biblioteca.reserva.service.ReservaService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
    @ApiResponse(responseCode = "201", description = "Reserva criada")
    public ResponseEntity<ReservaResponse> criarReserva(@RequestBody @Valid CreateReservaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.criarReserva(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> buscarReservaPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(reservaService.buscarReservaPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<ReservaResponse>> buscarReservas(
            @RequestParam(required = false) UUID usuarioId,
            @RequestParam(required = false) UUID livroId,
            @RequestParam(required = false) ReservaStatus status,
            @PageableDefault(
                    size = 20,
                    sort = {"dataReserva", "createdAt", "id"},
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        ReservaFiltroRequest filtro = new ReservaFiltroRequest(usuarioId, livroId, status);
        return ResponseEntity.ok(reservaService.buscarReservas(filtro, pageable));
    }

    @PatchMapping("/{id}/cancelamento")
    public ResponseEntity<ReservaResponse> cancelarReserva(@PathVariable UUID id) {
        return ResponseEntity.ok(reservaService.cancelarReserva(id));
    }

    @PatchMapping("/{id}/retirada")
    public ResponseEntity<EmprestimoResponse> confirmarRetirada(@PathVariable UUID id) {
        return ResponseEntity.ok(reservaService.confirmarRetirada(id));
    }
}
