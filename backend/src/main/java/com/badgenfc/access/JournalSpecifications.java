package com.badgenfc.access;

import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public class JournalSpecifications {
    private JournalSpecifications() {
        // Classe utilitaire : que des méthodes statiques, pas d'instance
    }

    // horodatage >= debut
    public static Specification<JournalAcces> aPartirDe(Instant debut) {
        return (racine, requete, cb) -> cb.greaterThanOrEqualTo(racine.<Instant>get("horodatage"), debut);
    }

    // horodatage < fin (fin exclue)
    public static Specification<JournalAcces> avant(Instant fin) {
        return (racine, requete, cb) -> cb.lessThan(racine.<Instant>get("horodatage"), fin);
    }

    // porte.id = porteId
    public static Specification<JournalAcces> porte(Long porteId) {
        return (racine, requete, cb) -> cb.equal(racine.get("porte").get("id"), porteId);
    }

    // utilisateur.id = utilisateurId
    public static Specification<JournalAcces> utilisateur(Long utilisateurId) {
        return (racine, requete, cb) -> cb.equal(racine.get("utilisateur").get("id"), utilisateurId);
    }

    // resultat = AUTORISE ou REFUSE
    public static Specification<JournalAcces> resultat(ResultatAcces resultat) {
        return (racine, requete, cb) -> cb.equal(racine.get("resultat"), resultat);
    }

}
