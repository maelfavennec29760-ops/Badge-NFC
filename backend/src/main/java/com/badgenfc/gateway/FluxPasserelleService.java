package com.badgenfc.gateway;

import com.badgenfc.access.DroitsModifies;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FluxPasserelleService {
    // Id de la passerelle -> sa connexion ouverte
    private final Map<Long, SseEmitter> connectees = new ConcurrentHashMap<>();

    public SseEmitter abonner(Long passerelleId) {
        SseEmitter emitter = new SseEmitter(0L); // 0 = jamais d'expiration
        SseEmitter ancienne = connectees.put(passerelleId, emitter);
        if(ancienne != null) {
            ancienne.complete(); // Une seule connexion par passerelle
        }
        // remove(clé, valeur) : ne retire que CETTE connexion, pas une de plus
        emitter.onCompletion(() -> connectees.remove(passerelleId, emitter));
        emitter.onTimeout(() -> connectees.remove(passerelleId, emitter));
        emitter.onError(e -> connectees.remove(passerelleId, emitter));
        envoyer(passerelleId, "connecte", "ok");
        return emitter;
    }

    // Renvoie false si la passerelle n'est pas connectée
    public boolean envoyer(Long passerelleId, String type, Object donnees) {
        SseEmitter emitter = connectees.get(passerelleId);
        if(emitter == null) {
            return false;
        }
        try {
            emitter.send(SseEmitter.event().name(type).data(donnees));
            return true;
        } catch (IOException | IllegalStateException e) {
            connectees.remove(passerelleId, emitter);
            return false;
        }
    }

    // Les droits ont changé : chaque passerelle connectée doit refaire sa copie
    @TransactionalEventListener
    public void surDroitsModifies(DroitsModifies evenement) {
        connectees.keySet().forEach(e -> envoyer(e, "droits", "ok"));
    }

    public Set<Long> idsConnectees() {
        return Set.copyOf(connectees.keySet());
    }

    // Toutes les 20s : garde la connexion ouverte et repère les passerelles parties
    @Scheduled(fixedRate = 20_000)
    public void ping() {
        connectees.keySet().forEach(e -> envoyer(e, "ping", "ok"));
    }
}
