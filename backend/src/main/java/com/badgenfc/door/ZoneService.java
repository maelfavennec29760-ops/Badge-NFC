package com.badgenfc.door;

import com.badgenfc.error.ConflitException;
import com.badgenfc.error.RessourceIntrouvableException;
import com.badgenfc.user.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class ZoneService {
    private final ZoneRepository zoneRepository;
    private final PorteRepository porteRepository;
    private final RoleRepository roleRepository;

    public ZoneService(ZoneRepository zoneRepository, PorteRepository porteRepository, RoleRepository roleRepository) {
        this.zoneRepository = zoneRepository;
        this.porteRepository = porteRepository;
        this.roleRepository = roleRepository;
    }

    // Liste toutes les zones
    @Transactional(readOnly = true)
    public List<ZoneResponse> lister() {
        return zoneRepository.findAll().stream()
                .map(ZoneResponse::depuis)
                .toList();
    }

    // Renvoie une zone par son id, ou une erreur 404
    @Transactional(readOnly = true)
    public ZoneResponse trouver(Long id) {
        return ZoneResponse.depuis(chercher(id));
    }

    // Créer une zone, ou lève une erreur 409 si le nom est déjà pris
    @Transactional
    public ZoneResponse creer(ZoneRequest requete) {
        String nom = requete.nom().trim();
        if (zoneRepository.existsByNom(nom)) {
            throw new ConflitException("La zone < " + nom + " > existe déjà");
        }
        Zone zone = zoneRepository.save(new Zone(nom));
        return ZoneResponse.depuis(zone);
    }

    @Transactional
    public ZoneResponse modifier(Long id, ZoneRequest requete) {
        Zone zone = chercher(id);
        String nom = requete.nom().trim();
        if(zoneRepository.existsByNomAndIdNot(nom, id)) {
            throw new ConflitException("La zone < " + nom + " > existe déjà");
        }
        zone.setNom(nom);
        return ZoneResponse.depuis(zone);
    }

    // Supprime une zone, seulement si elle n'a plus de porte ni de rôle
    @Transactional
    public void supprimer(Long id) {
        Zone zone = chercher(id);
        if(porteRepository.existsByZoneId(id)) {
            throw new ConflitException("impossible de supprimer cette zone : elle contient encore des portes");
        }
        if(roleRepository.existsByZonesId(id)) {
            throw new ConflitException("Impossible de supprimer cette zone : elle est encore assignée à un ou plusieurs rôles");
        }
        zoneRepository.delete(zone);
    }

    // Méthode interne : trouver l'entité ou lève une exception 404
    private Zone chercher(Long id) {
        return zoneRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Zone " + id + " introuvable"));
    }
}
