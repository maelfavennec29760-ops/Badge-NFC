-- Un badge et son salarié, tels que le serveur les connaît
CREATE TABLE IF NOT EXISTS droit_badge (
                                           badge_uuid     TEXT PRIMARY KEY,
                                           uid_carte      TEXT NOT NULL,
                                           bloque         INTEGER NOT NULL,
                                           salarie        TEXT NOT NULL,
                                           actif          INTEGER NOT NULL,
                                           acces_dimanche INTEGER NOT NULL
);

-- Les portes que chaque badge peut ouvrir
CREATE TABLE IF NOT EXISTS droit_porte (
                                           badge_uuid   TEXT NOT NULL,
                                           numero_porte INTEGER NOT NULL,
                                           PRIMARY KEY (badge_uuid, numero_porte)
    );
-- Les passages faits hors ligne, en attente d'envoi au serveur
CREATE TABLE IF NOT EXISTS passage_en_attente (
                                                  id             INTEGER PRIMARY KEY AUTOINCREMENT,
                                                  evenement_uuid TEXT NOT NULL UNIQUE,
                                                  horodatage     TEXT NOT NULL,
                                                  uid_carte      TEXT NOT NULL,
                                                  badge_uuid     TEXT,
                                                  numero_porte   INTEGER NOT NULL,
                                                  resultat       TEXT NOT NULL,
                                                  motif          TEXT
);
-- Les pointages faits hors ligne, en attente d'envoi au serveur
CREATE TABLE IF NOT EXISTS pointage_en_attente (
                                                   id             INTEGER PRIMARY KEY AUTOINCREMENT,
                                                   evenement_uuid TEXT NOT NULL UNIQUE,
                                                   horodatage     TEXT NOT NULL,
                                                   badge_uuid     TEXT NOT NULL
);
-- Les badges encodés hors ligne, en attente d'envoi au serveur
CREATE TABLE IF NOT EXISTS encodage_en_attente (
                                                   id                 INTEGER PRIMARY KEY AUTOINCREMENT,
                                                   badge_uuid         TEXT NOT NULL UNIQUE,
                                                   ancien_badge_uuid  TEXT NOT NULL,
                                                   uid_carte          TEXT NOT NULL
);