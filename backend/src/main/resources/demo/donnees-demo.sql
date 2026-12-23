-- Données de démo : une petite usine fictive (tous les noms sont inventés)

-- ---------- Groupes et rôles ----------
INSERT INTO groupe (nom) VALUES
                             ('Direction et administration'), ('Production'), ('Logistique'), ('Technique');

INSERT INTO role (nom, acces_dimanche, groupe_id)
SELECT v.nom, v.dimanche, g.id
FROM (VALUES
          ('Direction',                 TRUE,  'Direction et administration'),
          ('Employé administratif',     FALSE, 'Direction et administration'),
          ('Chef d''atelier',           FALSE, 'Production'),
          ('Opérateur de production',   FALSE, 'Production'),
          ('Magasinier',                FALSE, 'Logistique'),
          ('Technicien de maintenance', TRUE,  'Technique'),
          ('Technicien de laboratoire', FALSE, 'Technique'),
          ('Administrateur systèmes',   TRUE,  'Technique')
     ) AS v(nom, dimanche, groupe)
         JOIN groupe g ON g.nom = v.groupe;

-- ---------- Zones et portes (les mêmes que sur le plan de l'usine) ----------
INSERT INTO zone (nom) VALUES
                           ('Accueil'), ('Bureaux'), ('Laboratoire'),
                           ('Salle serveurs'), ('Atelier de production'), ('Entrepôt');

INSERT INTO porte (numero, nom, svg_id, zone_id)
SELECT v.numero, v.nom, 'porte-' || v.numero, z.id
FROM (VALUES
          (1,  'Entrée principale',     'Accueil'),
          (2,  'Accueil - Atelier',     'Atelier de production'),
          (3,  'Accueil - Bureaux',     'Bureaux'),
          (4,  'Bureaux - Laboratoire', 'Laboratoire'),
          (5,  'Laboratoire - Atelier', 'Laboratoire'),
          (6,  'Salle serveurs',        'Salle serveurs'),
          (7,  'Atelier - Entrepôt',    'Entrepôt'),
          (8,  'Quai de livraison',     'Entrepôt'),
          (9,  'Sortie atelier',        'Atelier de production'),
          (10, 'Entrée du personnel',   'Bureaux')
     ) AS v(numero, nom, zone)
         JOIN zone z ON z.nom = v.zone;

-- ---------- Quelles zones chaque rôle peut ouvrir ----------
INSERT INTO role_zone (role_id, zone_id)
SELECT r.id, z.id
FROM (VALUES
          ('Employé administratif',     'Accueil'), ('Employé administratif',     'Bureaux'),
          ('Chef d''atelier',           'Accueil'), ('Chef d''atelier',           'Bureaux'),
          ('Chef d''atelier',           'Atelier de production'), ('Chef d''atelier', 'Entrepôt'),
          ('Opérateur de production',   'Accueil'), ('Opérateur de production',   'Atelier de production'),
          ('Magasinier',                'Accueil'), ('Magasinier',                'Atelier de production'),
          ('Magasinier',                'Entrepôt'),
          ('Technicien de laboratoire', 'Accueil'), ('Technicien de laboratoire', 'Bureaux'),
          ('Technicien de laboratoire', 'Laboratoire'),
          ('Administrateur systèmes',   'Accueil'), ('Administrateur systèmes',   'Bureaux'),
          ('Administrateur systèmes',   'Salle serveurs')
     ) AS v(role, zone)
         JOIN role r ON r.nom = v.role
         JOIN zone z ON z.nom = v.zone;

-- La direction et la maintenance ouvrent toutes les zones
INSERT INTO role_zone (role_id, zone_id)
SELECT r.id, z.id
FROM role r CROSS JOIN zone z
WHERE r.nom IN ('Direction', 'Technicien de maintenance');

-- ---------- Salariés ----------
INSERT INTO utilisateur (matricule, nom, prenom, service, actif, role_id)
SELECT v.matricule, v.nom, v.prenom, v.service, v.actif, r.id
FROM (VALUES
          -- Les 5 « acteurs » : sans badge, à encoder sur les vraies cartes
          ('EMP-001', 'Morvan',   'Claire',  'Direction',      TRUE,  'Direction'),
          ('EMP-002', 'Le Gall',  'Thomas',  'Production',     TRUE,  'Opérateur de production'),
          ('EMP-003', 'Benali',   'Samira',  'Logistique',     TRUE,  'Magasinier'),
          ('EMP-004', 'Kervella', 'Yann',    'Maintenance',    TRUE,  'Technicien de maintenance'),
          ('EMP-005', 'Dubois',   'Lucas',   'Production',     TRUE,  'Opérateur de production'),
          -- Les autres : badge fictif, seulement en base
          ('EMP-006', 'Rousseau', 'Julie',   'Comptabilité',   TRUE,  'Employé administratif'),
          ('EMP-007', 'Nguyen',   'Marc',    'Production',     TRUE,  'Chef d''atelier'),
          ('EMP-008', 'Petit',    'Sophie',  'Production',     TRUE,  'Opérateur de production'),
          ('EMP-009', 'Garnier',  'Hugo',    'Production',     TRUE,  'Opérateur de production'),
          ('EMP-010', 'Diallo',   'Aminata', 'Qualité',        TRUE,  'Technicien de laboratoire'),
          ('EMP-011', 'Lefèvre',  'Antoine', 'Informatique',   TRUE,  'Administrateur systèmes'),
          ('EMP-012', 'Moreau',   'Camille', 'Logistique',     TRUE,  'Magasinier'),
          ('EMP-013', 'Costa',    'Inès',    'Ressources humaines', TRUE, 'Employé administratif'),
          ('EMP-014', 'Robin',    'Paul',    'Production',     FALSE, 'Opérateur de production')
     ) AS v(matricule, nom, prenom, service, actif, role)
         JOIN role r ON r.nom = v.role
ORDER BY v.matricule;

-- Exception individuelle : Sophie peut aussi ouvrir le quai de livraison
INSERT INTO utilisateur_porte (utilisateur_id, porte_id)
SELECT u.id, p.id
FROM utilisateur u CROSS JOIN porte p
WHERE u.matricule = 'EMP-008' AND p.numero = 8;

-- ---------- Badges fictifs (aucune vraie carte n'a un UID en « DEMO ») ----------
INSERT INTO badge (badge_uuid, uid_carte, encode_le, utilisateur_id)
SELECT gen_random_uuid(), 'DEMO' || right(matricule, 3), now() - INTERVAL '60 days', id
FROM utilisateur
WHERE matricule >= 'EMP-006';

-- Paul a quitté l'entreprise : son badge est bloqué
UPDATE badge
SET statut = 'BLOQUE', motif_blocage = 'DEPART', bloque_le = now() - INTERVAL '10 days'
WHERE uid_carte = 'DEMO014';