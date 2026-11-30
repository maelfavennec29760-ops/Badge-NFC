package com.badgenfc.user;

import com.badgenfc.door.Porte;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Utilisateur {
    // Identifiant technique, généré par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Matricule de l'employé, unique (identifiant métier)
    @Column(nullable = false, unique = true, length = 50)
    private String matricule;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    // Service (ex : Logistique), juste pour info
    private String service;

    // Chemin de la photo sur le disque du serveur
    private String photoPath;

    // Un utilisateur désactivé ne peut plus ouvrir aucune porte
    private boolean actif = true;

    // Rôle de l'utilisateur (colonne role_id) : porte ses droits d'accès
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id")
    private Role role;

    // Portes accordées en plus de celles du rôle (table utilisateur_porte)
    @ManyToMany
    @JoinTable(name = "utilisateur_porte",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "porte_id"))
    private Set<Porte> portesEnException = new HashSet<>();

    // Date de création, remplie automatiquement et jamais modifiée
    @Column(nullable = false, updatable = false)
    private Instant creeLe;

    // Appelée par Hibernate juste avant le premier INSERT
    @PrePersist
    void avantInsertion() {
        this.creeLe = Instant.now();
    }

    // Constructeur réservé à Hibernate
    protected Utilisateur() {}

    public Utilisateur(String matricule, String nom, String prenom, Role role) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Set<Porte> getPortesEnException() {
        return portesEnException;
    }

    public Instant getCreeLe() {
        return creeLe;
    }

}
