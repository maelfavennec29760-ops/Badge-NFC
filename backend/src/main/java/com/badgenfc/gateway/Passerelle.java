package com.badgenfc.gateway;


import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Passerelle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Column(name = "cle_api_hash", nullable = false, length = 100)
    private String cleApiHash;

    @Column(name = "derniere_connexion")
    private Instant derniereConnexion;

    @Column(nullable = false)
    private boolean actif = true;

    // Constructeur vide, éxigé par JPA
    protected Passerelle() {

    }

    public Passerelle(String nom, String cleApiHash) {
        this.nom = nom;
        this.cleApiHash = cleApiHash;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public boolean isActif() {
        return actif;
    }

    public Instant getDerniereConnexion() {
        return derniereConnexion;
    }

    // Note l'heure de la dernière requête reçue de cette passerelle
    public void enregistrerConnexion() {
        this.derniereConnexion = Instant.now();
    }

    public void desactiver() {
        this.actif = false;
    }

}
