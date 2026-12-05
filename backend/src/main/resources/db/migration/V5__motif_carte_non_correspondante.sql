-- =========================================================
-- V5 : nouveau motif de refus dans le journal des accès
-- =========================================================

-- 1. On supprime l'ancienne contrainte : elle ne connaît que les 6 motifs de la V2
--    (nom généré automatiquement par PostgreSQL : table_colonne_check)
ALTER TABLE journal_acces DROP CONSTRAINT journal_acces_motif_check;

-- 2. On la recrée avec le nouveau motif :
--    le contenu du badge est authentique, mais l'UID de la puce ne correspond pas
--    à celui enregistré, donc le badge a probablement été copié sur une autre carte
ALTER TABLE journal_acces ADD CONSTRAINT journal_acces_motif_check
    CHECK (motif IN ('BADGE_INCONNU', 'BADGE_BLOQUE', 'SIGNATURE_INVALIDE',
                     'UTILISATEUR_INACTIF', 'ACCES_NON_AUTORISE',
                     'FERMETURE_DIMANCHE', 'CARTE_NON_CORRESPONDANTE'));