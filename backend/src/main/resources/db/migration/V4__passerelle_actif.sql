-- =========================================================
-- V4 : activation des passerelles et recherche par clé
-- =========================================================

-- 1. Une passerelle peut être désactivée (volée, retirée) sans être supprimée
ALTER TABLE passerelle ADD COLUMN actif BOOLEAN NOT NULL DEFAULT TRUE;

-- 2. Le filtre retrouve la passerelle par le hachage de sa clé :
--    recherche rapide, et deux passerelles ne peuvent pas avoir la même clé
CREATE UNIQUE INDEX uq_passerelle_cle_api_hash ON passerelle(cle_api_hash);