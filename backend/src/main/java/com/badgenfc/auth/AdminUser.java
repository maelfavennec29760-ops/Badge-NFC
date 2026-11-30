package com.badgenfc.auth;

import jakarta.persistence.*;

@Entity
public class AdminUser {
    // Identifiant technique, généré par PostgreSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifiant de connexion, unique
    @Column(nullable = false, unique = true, length = 50)
    private String identifiant;

    // Empreinte BCrypt du mot de passe, jamais le mot de passe lui-même
    @Column(nullable = false, length = 100)
    private String motDePasseHash;

    // Constructeur réservé à Hibernate
    protected AdminUser() {}

    public AdminUser(String identifiant, String motDePasseHash) {
        this.identifiant = identifiant;
        this.motDePasseHash = motDePasseHash;
    }

    public Long getId() {
        return id;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }
}
