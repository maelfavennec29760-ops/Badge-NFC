package com.badgenfc.gateway;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Passerelle {
    // Identifiant technique, généré par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nom de l'installation, unique
    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    // Empreinte de la clé d'API, jamais la clé elle-même
    @Column(nullable = false, length = 100)
    private String cleApiHash;

    // Dernier contact avec le serveur (vide si jamais connecté)
    private Instant derniereConnexion;

    // Constructeur réservé à Hibernate
    protected Passerelle() {}

    public Passerelle(String nom,String cleApiHash) {
        this.nom = nom;
        this.cleApiHash = cleApiHash;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCleApiHash() {
        return cleApiHash;
    }

    public void setCleApiHash(String cleApiHash) {
        this.cleApiHash = cleApiHash;
    }

    public Instant getDerniereConnexion() {
        return derniereConnexion;
    }

    public void setDerniereConnexion(Instant derniereConenxion) {
        this.derniereConnexion = derniereConnexion;
    }
}
