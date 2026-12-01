package com.badgenfc.timeclock;


import com.badgenfc.gateway.Passerelle;
import com.badgenfc.user.Utilisateur;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
public class Pointage {
    // Identifiant technique, généré par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Généré par la passerelle au moment du badgeage : anti-doublon réseau
    @Column(nullable = false, unique = true, updatable = false)
    private UUID evenementUuid;

    // Heure réelle du pointage, fournie par la passerelle
    @Column(nullable = false, updatable = false)
    private Instant horodatage;

    // Stocké en texte : "ENTREE" ou "SORTIE"
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SensPointage sens;

    // Vrai si le pointage a été envoyé après une coupure réseau
    @Column(nullable = false)
    private boolean horsLigne;

    // Obligatoire : on ne pointe pas avec un badge inconnu
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passerelle_id")
    private Passerelle passerelle;

    // Constructeur réservé à Hibernate
    protected Pointage() {}

    public Pointage(UUID evenementUuid, Instant horodatage, SensPointage sens, boolean horsLigne, Utilisateur utilisateur, Passerelle passerelle) {
        this.evenementUuid = evenementUuid;
        this.horodatage = horodatage;
        this.sens = sens;
        this.horsLigne = horsLigne;
        this.utilisateur = utilisateur;
        this.passerelle = passerelle;
    }

    public Long getId() {
        return id;
    }

    public UUID getEvenementUuid() {
        return evenementUuid;
    }

    public Instant getHorodatage() {
        return horodatage;
    }

    public SensPointage getSens() {
        return sens;
    }

    public boolean isHorsLigne() {
        return horsLigne;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public Passerelle getPasserelle() {
        return passerelle;
    }
}
