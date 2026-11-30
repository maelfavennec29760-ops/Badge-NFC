package com.badgenfc.user;

import jakarta.persistence.*;

// Groupe de rôles (ex. : Production, Administration, Maintenance )
// Sert à classer les rôles

@Entity
public class Groupe {
    //Identifiant technique, généré par PostgreSQL
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    protected Groupe() {}
    public Groupe(String nom) { this.nom = nom; }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
