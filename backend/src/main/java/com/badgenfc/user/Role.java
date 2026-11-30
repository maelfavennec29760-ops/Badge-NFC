package com.badgenfc.user;

import com.badgenfc.door.Zone;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Role {
    //Identifiant technique, généré par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Nom du rôle unique
    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    //Autorise l'accès le dimanche, jour de fermeture
    private boolean accesDimanche = false;

    //Groupe auquel appartient le rôle
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "groupe_id")
    private Groupe groupe;

    //Zones attribuées au rôle
    @ManyToMany
    @JoinTable(name = "role_zone",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "zone_id"))
    private Set<Zone> zones = new HashSet<>();

    //Constructeur réservé à Hibernate
    protected Role() {
    }

    //Crée un nouveau rôle, sans zone autorisée pour l'instant
    public Role(String nom, Groupe groupe) {
        this.nom = nom;
        this.groupe = groupe;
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

    public boolean isAccesDimanche() {
        return accesDimanche;
    }

    public void setAccesDimanche(boolean accesDimanche) {
        this.accesDimanche = accesDimanche;
    }

    public Groupe getGroupe() {
        return groupe;
    }

    public void setGroupe(Groupe groupe) {
        this.groupe = groupe;
    }

    public Set<Zone> getZones() {
        return zones;
    }
}
