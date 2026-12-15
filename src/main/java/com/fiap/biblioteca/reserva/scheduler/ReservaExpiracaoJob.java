package com.fiap.biblioteca.reserva.scheduler;

import com.fiap.biblioteca.reserva.service.ReservaService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservaExpiracaoJob {

    private final ReservaService reservaService;

    public ReservaExpiracaoJob(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @Scheduled(cron = "0 * * * * *", zone = "America/Sao_Paulo")
    public void expirarReservasVencidas() {
        reservaService.expirarReservasVencidas();
    }
}
