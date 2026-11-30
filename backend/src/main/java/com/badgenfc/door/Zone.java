package com.badgenfc.door;

import jakarta.persistence.*;

@Entity
public class Zone {
    // Identifiant technique, généré par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nom de la zone, unique
    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    // Constructeur réservé à Hibernate
    protected Zone() {}

    public Zone(String nom) {
        this.nom = nom;
    }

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
