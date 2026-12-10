package com.badgenfc.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TicketFluxService {
    private static final Duration DUREE_VALIDITE = Duration.ofSeconds(30);

    // Ticket -> date d'expiration
    private final Map<String, Instant> tickets = new ConcurrentHashMap<>();

    public String creer() {
        Instant maintenant = Instant.now();
        tickets.values().removeIf(expiration -> expiration.isBefore(maintenant)); // Ménage des tickets expirés
        String ticket = UUID.randomUUID().toString();
        tickets.put(ticket, maintenant.plus(DUREE_VALIDITE));
        return ticket;
    }

    public boolean consommer(String ticket) {
        Instant expiration = tickets.remove(ticket); // remove = usage unique
        return expiration != null && expiration.isAfter(Instant.now());
    }
}
