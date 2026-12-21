package com.badgenfc.door;

import com.badgenfc.access.DroitsModifies;
import com.badgenfc.access.JournalAcces;
import com.badgenfc.access.JournalAccesRepository;
import com.badgenfc.error.ConflitException;
import com.badgenfc.error.RessourceIntrouvableException;
import com.badgenfc.user.UtilisateurRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PorteService {
    private final PorteRepository porteRepository;
    private final ZoneRepository zoneRepository;
    private final JournalAccesRepository journalAccesRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ApplicationEventPublisher publisher;

    public PorteService(PorteRepository porteRepository, ZoneRepository zoneRepository,
                        JournalAccesRepository journalAccesRepository, UtilisateurRepository utilisateurRepository, ApplicationEventPublisher publisher) {
        this.porteRepository = porteRepository;
        this.zoneRepository = zoneRepository;
        this.journalAccesRepository = journalAccesRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.publisher = publisher;
    }

    // Liste toutes les portes
    @Transactional(readOnly = true)
    public List<PorteResponse> lister() {
        return porteRepository.findAll().stream()
                .map(PorteResponse::depuis)
                .toList();
    }

    // Renvoie une porte par son id, ou une erreur 404
    @Transactional(readOnly = true)
    public PorteResponse trouver(Long id) {
        return PorteResponse.depuis(chercher(id));
    }

    // Créer une porte : numéro et identifiant SVG unique, zone existante
    @Transactional
    public PorteResponse creer(PorteRequest requete) {
        String nom = requete.nom().trim();
        String svgId = requete.svgId().trim();
        if(porteRepository.existsByNumero(requete.numero())) {
            throw new ConflitException("Le numéro " + requete.numero() + " est déjà utilisé");
        }
        if(porteRepository.existsBySvgId(svgId)) {
            throw new ConflitException("L'identifiant SVG " + svgId + " est déjà utilisé");
        }
        Zone zone = chercherZone(requete.zoneId());
        Porte porte = new Porte(requete.numero(), nom, svgId, zone);
        publisher.publishEvent(new DroitsModifies());
        return PorteResponse.depuis(porteRepository.save(porte));
    }

    // Modifie une porte existante
    @Transactional
    public PorteResponse modifier(Long id, PorteRequest requete) {
        Porte porte = chercher(id);
        String nom = requete.nom().trim();
        String svgId = requete.svgId().trim();
        if(porteRepository.existsByNumeroAndIdNot(requete.numero(), id)) {
            throw new ConflitException("Le numéro " + requete.numero() + " est déjà utilisé");
        }
        if(porteRepository.existsBySvgIdAndIdNot(svgId, id)) {
            throw new ConflitException("L'identifiant SVG " + svgId + " est déjà utilisé");
        }
        Zone zone = chercherZone(requete.zoneId());
        porte.setNumero(requete.numero());
        porte.setNom(nom);
        porte.setSvgId(svgId);
        porte.setZone(zone);
        publisher.publishEvent(new DroitsModifies());
        return PorteResponse.depuis(porte);
    }

    // Supprime une porte, seulement si elle n'a ni historique ni exception
    @Transactional
    public void supprimer(Long id) {
        Porte porte = chercher(id);
        if(journalAccesRepository.existsByPorteId(id)) {
            throw new ConflitException("Impossible de supprimer cette porte : elle a un historique de passage");
        }
        if(utilisateurRepository.existsByPortesEnExceptionId(id)) {
            throw new ConflitException("Impossible de supprimer cette porte : elle est attribuée en exception à des utilisateurs");
        }
        porteRepository.delete(porte);
        publisher.publishEvent(new DroitsModifies());
    }

    // Méthode interne : trouve la porte ou lève une exception 404
    private Porte chercher(Long id) {
        return porteRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Porte " + id + " introuvable"));
    }

    // Méthode interne : trouve la zone ou lève une exception
    private Zone chercherZone(Long zoneId) {
        return zoneRepository.findById(zoneId)
                .orElseThrow(() -> new RessourceIntrouvableException("Zone " + zoneId + " introuvable"));
    }

}
