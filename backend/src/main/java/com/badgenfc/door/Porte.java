package com.badgenfc.door;

import jakarta.persistence.*;

@Entity
public class Porte {
    // Identifiant technique, générer par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Numéro affiché sur la porte, choisi sur la passerelle (unique)
    @Column(nullable = false, unique = true)
    private Integer numero;

    // Nom lisible
    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    // Identifiant de la porte sur le plan SVG de l'usine (unique)
    @Column(nullable = false, unique = true, length = 50)
    private String svgId;

    // Zone à laquelle appartient la porte (colonne zone_id)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_id")
    private Zone zone;

    // Constructeur réservé à Hibernate
    protected Porte() {}

    public Porte(Integer numero, String nom, String svgId, Zone zone) {
        this.numero = numero;
        this.nom = nom;
        this.svgId = svgId;
        this.zone = zone;
    }

    public Long getId() {
        return id;
    }

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    public String getSvgId() {
        return svgId;
    }

    public void setSvgId(String svgId) {
        this.svgId = svgId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }
}
