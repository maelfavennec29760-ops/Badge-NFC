package com.badgenfc.timeclock;

import com.badgenfc.access.DecisionAcces;
import com.badgenfc.access.DecisionAccesService;
import com.badgenfc.access.ResultatAcces;
import com.badgenfc.badge.BadgeRepository;
import com.badgenfc.gateway.Passerelle;
import com.badgenfc.user.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PointageServiceTest {
    @Mock
    private PointageRepository pointageRepository;
    @Mock
    private DecisionAccesService decisionAccesService;
    @Mock
    private ApplicationEventPublisher publisher;
    @Mock
    private BadgeRepository badgeRepository;
    private PointageService service;
    private final Utilisateur paul = mock(Utilisateur.class);
    private final Passerelle passerelle = mock(Passerelle.class);

    // L'heure du badge testé. Les autres heures seront calculées à partir d'elle
    private static final Instant MAINTENANT = Instant.parse("2026-12-07T16:00:00Z");

    @BeforeEach
    void preparer() {
        // Construit à la main : @InjectMock ne sait pas fournir les deux Duration
        service = new PointageService(pointageRepository, decisionAccesService,
                Duration.ofMinutes(2),
                Duration.ofHours(14),
                publisher, badgeRepository);
    }

    // Une requête de pointeuse à l'heure donnée, avec un nouvel UUID
    private static PointageRequest requete(Instant horodatage) {
        return new PointageRequest(UUID.randomUUID(), horodatage, "04A1B2C3", "BADGE-0042.signature");
    }

    // Le service de décision reconnaît Paul
    private void badgeDePaulAutorise()  {
        DecisionAcces identification = mock(DecisionAcces.class);
        when(identification.resultat()).thenReturn(ResultatAcces.AUTORISE);
        when(identification.utilisateur()).thenReturn(paul);
        when(decisionAccesService.identifier(any(), any())).thenReturn(identification);
    }

    // Le dernier pointage de Paul en base
    private void dernierPointageDePaul(SensPointage sens, Instant horodatage) {
        when(pointageRepository.findFirstByUtilisateurIdOrderByHorodatageDesc(any()))
                .thenReturn(Optional.of(new Pointage(UUID.randomUUID(), horodatage, sens, false, paul, null)));
    }

    @Test
    void un_premier_pointage_est_une_entree() {
        badgeDePaulAutorise();
        // Aucun dernier pointage : Mockito renvoie Optional.empty() par défaut
        PointageResponse reponse = service.pointer(requete(MAINTENANT), passerelle);
        assertThat(reponse.resultat()).isEqualTo(ResultatAcces.AUTORISE);
        assertThat(reponse.sens()).isEqualTo(SensPointage.ENTREE);
        verify(pointageRepository).save(any(Pointage.class));
    }

    @Test
    void une_entree_il_y_a_8h_donne_une_sortie() {
        badgeDePaulAutorise();
        dernierPointageDePaul(SensPointage.ENTREE, MAINTENANT.minus(Duration.ofHours(8)));
        PointageResponse reponse = service.pointer(requete(MAINTENANT), passerelle);
        assertThat(reponse.sens()).isEqualTo(SensPointage.SORTIE);
        verify(pointageRepository).save(any(Pointage.class));
    }

    @Test
    void un_second_badge_dans_le_delai_est_ignore() {
        badgeDePaulAutorise();
        dernierPointageDePaul(SensPointage.ENTREE, MAINTENANT.minus(Duration.ofMinutes(1)));
        PointageResponse reponse = service.pointer(requete(MAINTENANT), passerelle);
        assertThat(reponse.sens()).isEqualTo(SensPointage.ENTREE);
        verify(pointageRepository, never()).save(any());
    }

    @Test
    void une_entree_de_plus_de_14h_redonne_une_entree() {
        badgeDePaulAutorise();
        dernierPointageDePaul(SensPointage.ENTREE, MAINTENANT.minus(Duration.ofHours(15)));
        PointageResponse reponse = service.pointer(requete(MAINTENANT), passerelle);
        assertThat(reponse.sens()).isEqualTo(SensPointage.ENTREE);
    }

    @Test
    void un_badge_refuse_n_enregistre_rien() {
        DecisionAcces refus = mock(DecisionAcces.class);
        when(refus.resultat()).thenReturn(ResultatAcces.REFUSE);
        when(decisionAccesService.identifier(any(), any())).thenReturn(refus);
        PointageResponse reponse = service.pointer(requete(MAINTENANT), passerelle);
        assertThat(reponse.resultat()).isEqualTo(ResultatAcces.REFUSE);
        assertThat(reponse.sens()).isNull();
        verify(pointageRepository, never()).save(any());
    }

    @Test
    void un_doublon_reseau_renvoie_la_meme_reponse_sans_rien_refaire() {
        PointageRequest requete = requete(MAINTENANT);
        Pointage dejaRecu = new Pointage(requete.evenementUuid(), MAINTENANT, SensPointage.SORTIE, false, paul, passerelle);
        when(pointageRepository.findByEvenementUuid(requete.evenementUuid())).thenReturn(Optional.of(dejaRecu));
        PointageResponse reponse = service.pointer(requete, passerelle);
        assertThat(reponse.sens()).isEqualTo(SensPointage.SORTIE);
        verify(decisionAccesService, never()).identifier(any(), any());
        verify(pointageRepository, never()).save(any());
    }
}
