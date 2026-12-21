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