package com.badgenfc.service;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@RestController
@RequestMapping("/api/flux")
public class FluxController {
    private final FluxService fluxService;
    private final TicketFluxService ticketFluxService;

    public FluxController(FluxService fluxService, TicketFluxService ticketFluxService) {
        this.fluxService = fluxService;
        this.ticketFluxService = ticketFluxService;
    }

    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter abonner(@RequestParam String ticket) {
        if (!ticketFluxService.consommer(ticket)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ticket invalide ou expiré");
        }
        return fluxService.abonner();
    }

    @PostMapping("/ticket")
    public Map<String, String> ticket() {
        return Map.of("ticket", ticketFluxService.creer());
    }
}
