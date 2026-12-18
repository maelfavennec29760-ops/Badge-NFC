package com.badgenfc.service;

import com.badgenfc.access.PassageEvenement;
import com.badgenfc.badge.EncodageEvenement;
import com.badgenfc.timeclock.PointageEvenement;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class FluxService {
    // Liste "thread-safe" : plusieurs requêtes peuvent s'abonner pendant une diffusion
    private final List<SseEmitter> abonnes = new CopyOnWriteArrayList<>();

    public SseEmitter abonner() {
        SseEmitter emitter = new SseEmitter(0L); // 0 = jamais d'expiration
        abonnes.add(emitter);
        emitter.onCompletion(() -> abonnes.remove(emitter));
        emitter.onTimeout(() -> abonnes.remove(emitter));
        emitter.onError(e -> abonnes.remove(emitter));
        envoyer(emitter, SseEmitter.event().name("connecte").data("ok"));
        return emitter;
    }

    // Type = "passage", "pointage" ou "porte"
    public void diffuser(String type, Object donnees) {
        abonnes.forEach(e -> envoyer(e, SseEmitter.event().name(type).data(donnees)));
    }

    // Un ping toutes les 20s pour éviter qu'un proxy coupe la connexion
    @Scheduled(fixedRate = 20_000)
    public void ping() {
        abonnes.forEach(e -> envoyer(e, SseEmitter.event().comment("ping")));
    }

    @TransactionalEventListener
    public void surPassage(PassageEvenement evenement) {
        diffuser("passage", evenement);
    }

    @TransactionalEventListener
    public void surPointage(PointageEvenement evenement) {
        diffuser("pointage", evenement);
    }

    @TransactionalEventListener
    public void surEncodage(EncodageEvenement evenement) {
        diffuser("encodage", evenement);
    }

    private void envoyer(SseEmitter emitter, SseEmitter.SseEventBuilder evenement) {
        try {
            emitter.send(evenement);
        } catch (IOException | IllegalStateException e) {
            abonnes.remove(emitter);
        }
    }
}
