package com.badgenfc.access;


import com.badgenfc.door.Porte;
import com.badgenfc.gateway.Passerelle;
import com.badgenfc.user.Utilisateur;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
public class JournalAcces {
    // Identifiant technique, généré par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Généré par la passerelle : empêche les doublons quand elle renvoie un passage
    @Column(nullable = false, unique = true, updatable = false)
    private UUID evenementUuid;

    // Heure du passage RÉEL, envoyé par la passerelle (pas Instantl.now())
    @Column(nullable = false, updatable = false)
    private Instant horodatage;

    // UID lu sur la carte, gardé même si le badge est inconnu
    @Column(nullable = false, length = 20)
    private String uidCarte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ResultatAcces resultat;

    // Rempli seulement en cas de refus
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private MotifRefus motif;

    @Column(nullable = false)
    private boolean horsLigne;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "porte_id")
    private Porte porte;

    // Null si le badge est inconnu
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passerelle_id")
    private Passerelle passerelle;

    // Constructeur réservé à Hibernate
    protected JournalAcces() {}

    // Constructeur privé : on passe obligatoirement par autorise() ou refuse()
    private JournalAcces(UUID evenementUuid, Instant horodatage, String uidCarte, ResultatAcces resultat, MotifRefus motif,
                         boolean horsLigne, Porte porte, Utilisateur utilisateur, Passerelle passerelle) {
        this.evenementUuid = evenementUuid;
        this.horodatage = horodatage;
        this.resultat = resultat;
        this.motif = motif;
        this.horsLigne = horsLigne;
        this.porte = porte;
        this.utilisateur = utilisateur;
        this.passerelle = passerelle;
        this.uidCarte = uidCarte;
    }

    // Accès autorisé : pas de motif, et l'utilisateur et forcément connu
    public static JournalAcces autorise(UUID evenementUuid, Instant horodatage, String uidCarte,
                                        boolean horsLigne, Porte porte, Utilisateur utilisateur, Passerelle passerelle) {
        return new JournalAcces(evenementUuid, horodatage, uidCarte, ResultatAcces.AUTORISE, null, horsLigne, porte, utilisateur, passerelle);
    }

    // Accès refusé : motif obligatoire, utilisateur null si le badge est inconnu
    public static JournalAcces refuse(UUID evenementUuid, Instant horodatage, String uidCarte,
                                      MotifRefus motif, boolean horsLigne, Porte porte,
                                      Utilisateur utilisateur, Passerelle passerelle) {
        if(motif == null) {
            throw new IllegalArgumentException("Un refus doit avoir un motif");
        }
        return new JournalAcces(evenementUuid, horodatage, uidCarte, ResultatAcces.REFUSE, motif, horsLigne, porte, utilisateur, passerelle);
    }

    public Long getId() {
        return id;
    }

    public UUID getEvenementUuid() {
        return evenementUuid;
    }

    public String getUidCarte() {
        return uidCarte;
    }

    public Instant getHorodatage() {
        return horodatage;
    }

    public ResultatAcces getResultat() {
        return resultat;
    }

    public MotifRefus getMotif() {
        return motif;
    }

    public boolean isHorsLigne() {
        return horsLigne;
    }

    public Porte getPorte() {
        return porte;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public Passerelle getPasserelle() {
        return passerelle;
    }
}
