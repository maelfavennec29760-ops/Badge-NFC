-- =========================================================
-- V3 : motif du blocage d'un badge
-- =========================================================

-- 1. Nouvelle colonne, vide pour l'instant
ALTER TABLE badge ADD COLUMN motif_blocage VARCHAR(10);

-- 2. Les badges déjà bloqués reçoivent le motif « AUTRE »,
--    sinon la règle de l'étape 4 serait violée dès sa création
UPDATE badge SET motif_blocage = 'AUTRE' WHERE statut = 'BLOQUE';

-- 3. Seules ces quatre valeurs sont acceptées
ALTER TABLE badge ADD CONSTRAINT ck_badge_motif_valeurs
    CHECK (motif_blocage IN ('PERDU', 'VOLE', 'DEPART', 'AUTRE'));

-- 4. Un badge bloqué a toujours un motif, un badge actif n'en a jamais
ALTER TABLE badge ADD CONSTRAINT ck_badge_motif_si_bloque
    CHECK ((statut = 'BLOQUE') = (motif_blocage IS NOT NULL));