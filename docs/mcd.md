# Modèle de données — Badge NFC

```mermaid
erDiagram
    GROUPE ||--o{ ROLE : contient
    ROLE ||--o{ ROLE_ZONE : autorise
    ZONE ||--o{ ROLE_ZONE : "est autorisée"
    ZONE ||--o{ PORTE : regroupe
    ROLE ||--o{ UTILISATEUR : attribue
    UTILISATEUR ||--o{ UTILISATEUR_PORTE : "a en exception"
    PORTE ||--o{ UTILISATEUR_PORTE : "est en exception"
    UTILISATEUR ||--o{ BADGE : possede
    PORTE ||--o{ JOURNAL_ACCES : concerne
    PASSERELLE ||--o{ JOURNAL_ACCES : envoie
    UTILISATEUR |o--o{ JOURNAL_ACCES : "est identifié"
    UTILISATEUR ||--o{ POINTAGE : pointe
    PASSERELLE ||--o{ POINTAGE : envoie

    GROUPE {
        bigint id PK
        varchar nom UK
    }
    ROLE {
        bigint id PK
        varchar nom UK
        boolean acces_dimanche "défaut false"
        bigint groupe_id FK
    }
    ZONE {
        bigint id PK
        varchar nom UK
    }
    ROLE_ZONE {
        bigint role_id PK, FK
        bigint zone_id PK, FK
    }
    PORTE {
        bigint id PK
        int numero UK
        varchar nom
        varchar svg_id UK "id de la porte sur le plan SVG"
        bigint zone_id FK
    }
    UTILISATEUR {
        bigint id PK
        varchar matricule UK
        varchar nom
        varchar prenom
        varchar service "information seulement"
        varchar photo_path "nullable"
        boolean actif "défaut true"
        bigint role_id FK
        timestamptz cree_le
    }
    UTILISATEUR_PORTE {
        bigint utilisateur_id PK, FK
        bigint porte_id PK, FK
    }
    BADGE {
        bigint id PK
        uuid badge_uuid UK "écrit et signé sur la carte"
        varchar uid_carte "UID physique de la carte"
        varchar statut "ACTIF | BLOQUE"
        timestamptz encode_le
        timestamptz bloque_le "nullable"
        bigint utilisateur_id FK
    }
    PASSERELLE {
        bigint id PK
        varchar nom UK
        varchar cle_api_hash
        timestamptz derniere_connexion "nullable"
    }
    JOURNAL_ACCES {
        bigint id PK
        timestamptz horodatage
        varchar uid_carte
        varchar resultat "AUTORISE | REFUSE"
        varchar motif "nullable si autorisé"
        boolean hors_ligne
        bigint porte_id FK
        bigint utilisateur_id FK "nullable : badge inconnu"
        bigint passerelle_id FK
    }
    POINTAGE {
        bigint id PK
        timestamptz horodatage
        varchar sens "ENTREE | SORTIE"
        boolean hors_ligne
        bigint utilisateur_id FK
        bigint passerelle_id FK
    }
    ADMIN_USER {
        bigint id PK
        varchar identifiant UK
        varchar mot_de_passe_hash
    }
```

## Règles d'intégrité
- Un seul badge actif par utilisateur : index unique partiel sur `badge(utilisateur_id) WHERE statut = 'ACTIF'`.
- Une carte physique n'est active que sur un seul badge : index unique partiel sur `badge(uid_carte) WHERE statut = 'ACTIF'`.
- Motifs de refus : `BADGE_INCONNU`, `BADGE_BLOQUE`, `SIGNATURE_INVALIDE`, `UTILISATEUR_INACTIF`, `ACCES_NON_AUTORISE`, `FERMETURE_DIMANCHE`.
- Les sessions, les totaux, les heures supplémentaires et les oublis sont calculés à partir de `pointage`, jamais stockés.