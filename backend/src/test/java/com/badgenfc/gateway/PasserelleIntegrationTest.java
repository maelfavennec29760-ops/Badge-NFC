package com.badgenfc.gateway;

import com.badgenfc.TestIntegration;
import com.badgenfc.badge.Badge;
import com.badgenfc.badge.BadgeRepository;
import com.badgenfc.badge.SignatureBadge;
import com.badgenfc.door.Porte;
import com.badgenfc.door.PorteRepository;
import com.badgenfc.door.Zone;
import com.badgenfc.door.ZoneRepository;
import com.badgenfc.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional // Annule tout à la fin de chaque test : le suivant repart d'une base vide
class PasserelleIntegrationTest extends TestIntegration {
    private static final String CARTE = "04A2B3C4";

    @Autowired private ZoneRepository zones;
    @Autowired private PorteRepository portes;
    @Autowired private GroupeRepository groupes;
    @Autowired private RoleRepository roles;
    @Autowired private UtilisateurRepository utilisateurs;
    @Autowired private BadgeRepository badges;
    @Autowired private PasserelleService passerelles;
    @Autowired private SignatureBadge signature;

    private UUID badgeUuid;
    private String cleApi;

    @BeforeEach // Exécuté avant chaques tests
    void preparer() {
        Zone atelier = zones.save(new Zone("Atelier"));
        Zone bureaux = zones.save(new Zone("Bureaux"));
        portes.save(new Porte(1, "Porte atelier", "porte-1", atelier));
        portes.save(new Porte(2, "Porte bureaux", "porte-2", bureaux));
        Role operateur = new Role("Opérateur", groupes.save(new Groupe("Production")));
        operateur.getZones().add(atelier);
        operateur.setAccesDimanche(true); // Sinon les tests échouerait le dimanche
        roles.save(operateur);
        Utilisateur jean = utilisateurs.save(new Utilisateur("M001", "AiMarre", "Jean", operateur));
        badgeUuid = UUID.randomUUID();
        badges.save(new Badge(badgeUuid, CARTE, jean));
        cleApi = passerelles.creer("Passerelle de test").cleApi();
    }

    // Envoi un passage, comme le ferait la vraie passerelle
    private ResultActions passer(String contenuBadge, int numeroPorte) throws Exception {
        return mvc.perform(post("/api/gateway/passages")
                .header("X-API-Key", cleApi)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"evenementUuid": "%s", "horodatage": "%s", "uidCarte": "%s", "contenuBadge": "%s", "numeroPorte": "%s"}
                        """.formatted(UUID.randomUUID(), Instant.now(), CARTE, contenuBadge, numeroPorte)));
    }

    // Annonce un badge encodé pendant une panne, à la place ce celui de Jean
    private ResultActions envoyerEncodage(UUID nouveauUuid) throws Exception {
        return mvc.perform(post("/api/gateway/encodages/hors-ligne")
                .header("X-API-Key", cleApi)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"badgeUuid": "%s", "ancienBadgeUuid": "%s", "uidCarte": "%s"}
                        """.formatted(nouveauUuid, badgeUuid, CARTE)));
    }

    @Test
    void bonBadge_ouvreLaPorte() throws Exception {
        passer(signature.signer(badgeUuid.toString()), 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultat").value("AUTORISE"))
                .andExpect(jsonPath("$.salarie").value("Jean AiMarre"));
    }

    @Test
    void porteSansDroit_estRefuse() throws Exception {
        passer(signature.signer(badgeUuid.toString()), 2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultat").value("REFUSE"))
                .andExpect(jsonPath("$.motif").value("ACCES_NON_AUTORISE"));
    }

    @Test
    void badgeFalsifie_estRefuse() throws Exception {
        passer(badgeUuid + ".fausse-signature", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultat").value("REFUSE"))
                .andExpect(jsonPath("$.motif").value("SIGNATURE_INVALIDE"));
    }

    @Test
    void encodageHorsLigne_remplaceLAncienBadge() throws Exception {
        UUID nouveauUuid = UUID.randomUUID();
        envoyerEncodage(nouveauUuid).andExpect(status().isNoContent());
        // Le nouveau badge ouvre la porte 1
        passer(signature.signer(nouveauUuid.toString()), 1)
                .andExpect(jsonPath("$.resultat").value("AUTORISE"));
        // L'ancien ne l'ouvre plus
        passer(signature.signer(badgeUuid.toString()), 1)
                .andExpect(jsonPath("$.resultat").value("REFUSE"))
                .andExpect(jsonPath("$.motif").value("BADGE_BLOQUE"));
    }

    @Test
    void encodageRecuDeuxFois_neCreeQuUnBadge() throws Exception {
        UUID nouveauUuid = UUID.randomUUID();
        envoyerEncodage(nouveauUuid).andExpect(status().isNoContent());
        envoyerEncodage(nouveauUuid).andExpect(status().isNoContent());
        assertEquals(2, badges.count());
    }

}
