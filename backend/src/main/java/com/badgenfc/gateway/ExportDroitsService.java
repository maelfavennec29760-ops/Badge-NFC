package com.badgenfc.gateway;

import com.badgenfc.access.DecisionAccesService;
import com.badgenfc.badge.Badge;
import com.badgenfc.badge.BadgeRepository;
import com.badgenfc.badge.StatutBadge;
import com.badgenfc.door.Porte;
import com.badgenfc.door.PorteRepository;
import com.badgenfc.user.Utilisateur;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
public class ExportDroitsService {
    private final BadgeRepository badgeRepository;
    private final PorteRepository porteRepository;
    private final DecisionAccesService decisionAccesService;
    private final Clock horloge;

    public ExportDroitsService(BadgeRepository badgeRepository, PorteRepository porteRepository, DecisionAccesService decisionAccesService, Clock horloge) {
        this.badgeRepository = badgeRepository;
        this.porteRepository = porteRepository;
        this.decisionAccesService = decisionAccesService;
        this.horloge = horloge;
    }

    @Transactional(readOnly = true)
    public ExportDroitsResponse exporter() {
        List<Porte> portes = porteRepository.findAll();
        List<DroitBadge> badges = badgeRepository.findAll().stream()
                .map(badge -> versDroit(badge, portes))
                .toList();
        return new ExportDroitsResponse(horloge.instant(), badges);
    }

    private DroitBadge versDroit(Badge badge, List<Porte> portes) {
        Utilisateur utilisateur = badge.getUtilisateur();
        List<Integer> numeros = portes.stream()
                .filter(porte -> decisionAccesService.aLeDroit(utilisateur, porte))
                .map(Porte::getNumero)
                .toList();
        return new DroitBadge(
                badge.getBadgeUuid(),
                badge.getUidCarte(),
                badge.getStatut() == StatutBadge.BLOQUE,
                utilisateur.getPrenom() + " " + utilisateur.getNom(),
                utilisateur.isActif(),
                utilisateur.getRole().isAccesDimanche(),
                numeros
        );
    }
}
