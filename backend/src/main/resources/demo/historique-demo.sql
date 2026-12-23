-- Historique de démo : 3 semaines de passages et de pointages, calculées à partir d'aujourd'hui

-- Le hasard donne toujours la même suite de valeurs
SELECT setseed(0.42);

-- ---------- Passerelles fictives (clé inutilisable : ce n'est pas un vrai hachage) ----------
INSERT INTO passerelle (nom, cle_api_hash) VALUES
                                               ('Démo - Portes',    'demo-aucune-cle-1'),
                                               ('Démo - Pointeuse', 'demo-aucune-cle-2');

-- ---------- Journées de travail : une ligne par salarié et par jour ouvré ----------
CREATE TEMPORARY TABLE journee ON COMMIT DROP AS
SELECT u.id AS utilisateur_id, u.matricule, u.role_id, b.uid_carte, j.jour::date AS jour,
       -- Arrivée entre 8 h 35 et 8 h 58, sauf environ un retard sur douze
    CASE WHEN random() < 0.08
             THEN TIME '09:06' + random() * INTERVAL '20 minutes'
    ELSE TIME '08:35' + random() * INTERVAL '23 minutes' END AS arrivee,
       TIME '12:05' + random() * INTERVAL '15 minutes' AS pause,
       TIME '13:00' + random() * INTERVAL '15 minutes' AS reprise,
       -- Marc, chef d'atelier, reste plus tard : il aura des heures supplémentaires
       CASE WHEN u.matricule = 'EMP-007'
            THEN TIME '18:00' + random() * INTERVAL '30 minutes'
            ELSE TIME '16:35' + random() * INTERVAL '20 minutes' END AS depart
FROM utilisateur u
JOIN badge b ON b.utilisateur_id = u.id AND b.statut = 'ACTIF'
CROSS JOIN generate_series(CURRENT_DATE - 21, CURRENT_DATE, INTERVAL '1 day') AS j(jour)
WHERE EXTRACT(ISODOW FROM j.jour) < 6;

-- ---------- Pointages ----------
INSERT INTO pointage (evenement_uuid, horodatage, sens, utilisateur_id, passerelle_id)
SELECT gen_random_uuid(), t.instant, t.sens, t.utilisateur_id,
       (SELECT id FROM passerelle WHERE nom = 'Démo - Pointeuse')
FROM (
         SELECT j.utilisateur_id, h.sens, (j.jour + h.heure) AT TIME ZONE 'Europe/Paris' AS instant
         FROM journee j
                  CROSS JOIN LATERAL (VALUES
                                          ('ENTREE', j.arrivee), ('SORTIE', j.pause),
                                          ('ENTREE', j.reprise), ('SORTIE', j.depart)
             ) AS h(sens, heure)
         -- Hugo a oublié de pointer sa sortie jeudi dernier
         WHERE NOT (j.matricule = 'EMP-009' AND h.sens = 'SORTIE' AND h.heure = j.depart
             AND j.jour = date_trunc('week', CURRENT_DATE)::date - 4)
     ) t
WHERE t.instant <= now()
ORDER BY t.instant;

-- ---------- Passages autorisés ----------
INSERT INTO journal_acces (evenement_uuid, horodatage, uid_carte, resultat, hors_ligne,
                           porte_id, utilisateur_id, passerelle_id)
SELECT gen_random_uuid(), t.instant, t.uid_carte, 'AUTORISE',
       -- Panne simulée du serveur mercredi dernier, de 14 h à 15 h 30
       (t.instant AT TIME ZONE 'Europe/Paris') BETWEEN
           date_trunc('week', CURRENT_DATE)::timestamp - INTERVAL '5 days' + INTERVAL '14 hours'
    AND date_trunc('week', CURRENT_DATE)::timestamp - INTERVAL '5 days' + INTERVAL '15 hours 30 minutes',
    t.porte_id, t.utilisateur_id,
    (SELECT id FROM passerelle WHERE nom = 'Démo - Portes')
FROM (
    -- L'arrivée, par l'entrée principale
    SELECT j.utilisateur_id, j.uid_carte, p.id AS porte_id,
    (j.jour + j.arrivee - INTERVAL '2 minutes') AT TIME ZONE 'Europe/Paris' AS instant
    FROM journee j JOIN porte p ON p.numero = 1
    UNION ALL
    -- Puis cinq passages, seulement par des portes que le rôle peut ouvrir
    SELECT j.utilisateur_id, j.uid_carte, p.id,
    (j.jour + h.debut + random() * INTERVAL '40 minutes') AT TIME ZONE 'Europe/Paris'
    FROM journee j
    CROSS JOIN (VALUES (TIME '09:30'), (TIME '10:45'), (TIME '13:20'), (TIME '14:15'), (TIME '15:40')) AS h(debut)
    CROSS JOIN LATERAL (
    SELECT porte.id
    FROM porte JOIN role_zone rz ON rz.zone_id = porte.zone_id
    WHERE rz.role_id = j.role_id AND porte.numero <> 1 AND h.debut IS NOT NULL
    ORDER BY random()
    LIMIT 1
    ) p
    ) t
WHERE t.instant <= now()
ORDER BY t.instant;

-- ---------- Quelques refus, un par motif intéressant ----------
INSERT INTO journal_acces (evenement_uuid, horodatage, uid_carte, resultat, motif,
                           porte_id, utilisateur_id, passerelle_id)
SELECT gen_random_uuid(),
       (date_trunc('week', CURRENT_DATE)::timestamp - v.jours * INTERVAL '1 day' + v.heure) AT TIME ZONE 'Europe/Paris',
       v.uid_carte, 'REFUSE', v.motif, p.id, b.utilisateur_id,
       (SELECT id FROM passerelle WHERE nom = 'Démo - Portes')
FROM (VALUES
          -- jours = nombre de jours avant lundi : 1 = dimanche, 3 = vendredi, 4 = jeudi
          (4, INTERVAL '10 hours 12 minutes', 'DEMO009',  'ACCES_NON_AUTORISE', 6),
          (4, INTERVAL '10 hours 13 minutes', 'DEMO009',  'ACCES_NON_AUTORISE', 6),
          (3, INTERVAL '11 hours 41 minutes', 'DEMO012',  'ACCES_NON_AUTORISE', 4),
          (3, INTERVAL '8 hours 52 minutes',  'DEMO014',  'BADGE_BLOQUE',       1),
          (3, INTERVAL '16 hours 27 minutes', '5A3C91E7', 'SIGNATURE_INVALIDE', 8),
          (1, INTERVAL '15 hours 8 minutes',  'DEMO006',  'FERMETURE_DIMANCHE', 3)
     ) AS v(jours, heure, uid_carte, motif, numero)
         JOIN porte p ON p.numero = v.numero
         LEFT JOIN badge b ON b.uid_carte = v.uid_carte;