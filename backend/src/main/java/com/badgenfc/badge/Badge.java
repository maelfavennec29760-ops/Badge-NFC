package com.badgenfc.badge;

import com.badgenfc.user.Utilisateur;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
public class Badge {
    // Identifiant technique, généré par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifiant aléatoire écrit et signé sur la carte
    @Column(nullable = false, unique = true)
    private UUID badgeUuid;

    // Identifiant physique sur la carte NFC, lu par le lecteur
    @Column(nullable = false, unique = true)
    private String uidCarte;

    // Stocké en texte ("ACTIF" / "BLOQUE") grâce à EnumType.STRING
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatutBadge statut = StatutBadge.ACTIF;

    // Date d'encodage, remplie automatiquement et jamais modifié
    @Column(nullable = false, updatable = false)
    private Instant encodeLe;

    // Date du bloquage, vide tant que le badge est actif
    private Instant bloqueLe;

    // Propriétaire du badge (colonne utilisateur_id)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @PrePersist
    void avantInsertion() {
        this.encodeLe = Instant.now();
    }

    // Constructeur réservé à Hibernate
    protected Badge() {}

    public Badge(UUID badgeUuid, String uidCarte, Utilisateur utilisateur) {
        this.badgeUuid = badgeUuid;
        this.uidCarte = uidCarte;
        this.utilisateur = utilisateur;
    }

    // Bloque le badge : change le statut ET la date en même temps
    // Pour respecter la règle de la base (bloqué ⇔ date de bloquage)
    public void bloquer(MotifBlocage motif) {
        this.statut = StatutBadge.BLOQUE;
        this.bloqueLe = Instant.now();
        this.motifBlocage = motif;
    }

    // Débloque le badge : on remet lest trois champs dans l'état "actif"
    public void debloquer() {
        this.statut = StatutBadge.ACTIF;
        this.bloqueLe = null;
        this.motifBlocage = null;
    }

    // Raison du blocage, vide tant que le badge est actif
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private MotifBlocage motifBlocage;

    public Long getId() {
        return id;
    }

    public UUID getBadgeUuid() {
        return badgeUuid;
    }

    public String getUidCarte() {
        return uidCarte;
    }

    public StatutBadge getStatut() {
        return statut;
    }

    public Instant getEncodeLe() {
        return encodeLe;
    }

    public Instant getBloqueLe() {
        return bloqueLe;
    }

    public MotifBlocage getMotifBlocage() { return motifBlocage; }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }
}
