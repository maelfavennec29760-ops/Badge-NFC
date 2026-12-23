package com.badgenfc.config;

import com.badgenfc.TestIntegration;
import com.badgenfc.access.JournalAcces;
import com.badgenfc.access.JournalAccesRepository;
import com.badgenfc.door.Porte;
import com.badgenfc.door.PorteRepository;
import com.badgenfc.door.Zone;
import com.badgenfc.door.ZoneRepository;
import com.badgenfc.gateway.Passerelle;
import com.badgenfc.gateway.PasserelleRepository;
import com.badgenfc.timeclock.Pointage;
import com.badgenfc.timeclock.PointageRepository;
import com.badgenfc.timeclock.SensPointage;
import com.badgenfc.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.awt.*;
import java.time.Instant;
import java.time.Period;
import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class PurgeServiceTest extends TestIntegration {
    @Autowired private PurgeService purge;
    @Autowired private JournalAccesRepository journal;
    @Autowired private PointageRepository pointages;
    @Autowired private PasserelleRepository passerelles;
    @Autowired private ZoneRepository zones;
    @Autowired private PorteRepository portes;
    @Autowired private GroupeRepository groupes;
    @Autowired private RoleRepository roles;
    @Autowired private UtilisateurRepository utilisateurs;

    private Passerelle passerelle;
    private Porte porte;
    private Utilisateur jean;

    @BeforeEach
    void preparer() {
        passerelle = passerelles.save(new Passerelle("Passerelle de test", "hachage-de-test"));
        porte = portes.save(new Porte(1, "Porte atelier", "porte-1", zones.save(new Zone("Atelier"))));
        Role operateur = roles.save(new Role("Opérateur", groupes.save(new Groupe("Production"))));
        jean = utilisateurs.save(new Utilisateur("M001", "AiMarre", "Jean", operateur));
    }

    @Test
    void passages_supprimeApresTroisMois() {
        UUID ancien = creerPassage(Period.ofMonths(4));
        UUID recent = creerPassage(Period.ofMonths(1));
        purge.purger();
        assertThat(journal.findByEvenementUuid(ancien)).isEmpty();
        assertThat(journal.findByEvenementUuid(recent)).isPresent();
    }

    @Test
    void pointages_supprimesApresCinqAns() {
        UUID ancienPointages = creerPointage(Period.ofYears(6));
        UUID recentPointages = creerPointage(Period.ofYears(4));
        purge.purger();
        assertThat(pointages.findByEvenementUuid(ancienPointages)).isEmpty();
        assertThat(pointages.findByEvenementUuid(recentPointages)).isPresent();
    }

    // Enregistre un passage fait il y a "age" et renvoie son identifiant
    private UUID creerPassage(Period age) {
        UUID uuid = UUID.randomUUID();
        journal.save(JournalAcces.autorise(uuid, ilYA(age), "04A12B3C4", false, porte, jean, passerelle));
        return uuid;
    }

    private UUID creerPointage(Period age) {
        UUID uuid = UUID.randomUUID();
        pointages.save(new Pointage(uuid, ilYA(age), SensPointage.ENTREE, false, jean, passerelle));
        return uuid;
    }

    private Instant ilYA(Period age) {
        return ZonedDateTime.now().minus(age).toInstant();
    }
}
