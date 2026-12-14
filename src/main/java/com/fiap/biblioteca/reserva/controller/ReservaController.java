package com.fiap.biblioteca.reserva.controller;

import com.fiap.biblioteca.reserva.dto.CreateReservaRequest;
import com.fiap.biblioteca.reserva.dto.ReservaFiltroRequest;
import com.fiap.biblioteca.reserva.dto.ReservaResponse;
import com.fiap.biblioteca.reserva.entity.ReservaStatus;
import com.fiap.biblioteca.reserva.service.ReservaService;
import jakarta.validation.Valid;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> criarReserva(@RequestBody @Valid CreateReservaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.criarReserva(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> buscarReservaPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(reservaService.buscarReservaPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<ReservaResponse>> buscarReservas(
            @RequestParam(required = false) UUID usuarioId,
            @RequestParam(required = false) UUID livroId,
            @RequestParam(required = false) ReservaStatus status
    ) {
        ReservaFiltroRequest filtro = new ReservaFiltroRequest(usuarioId, livroId, status);
        return ResponseEntity.ok(reservaService.buscarReservas(filtro));
    }

    @PatchMapping("/{id}/cancelamento")
    public ResponseEntity<ReservaResponse> cancelarReserva(@PathVariable UUID id) {
        return ResponseEntity.ok(reservaService.cancelarReserva(id));
    }
}
