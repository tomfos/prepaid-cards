-- ============================================================================
-- V3 - Partenaires
-- Le schema d'origine reduit le contact a un champ texte libre et ne prevoit
-- ni code de cloisonnement explicite, ni mode d'integration, ni identite
-- visuelle (logo/couleur) - tous necessaires au module Partenaires du CDC
-- (§8, EF-PRT) et deja attendus par le modele frontend (partenaire.model.ts).
-- ============================================================================

CREATE TYPE mode_integration AS ENUM ('api', 'cle_en_main');

ALTER TABLE partenaire
    DROP COLUMN contacts,
    ADD COLUMN contact_nom        TEXT,
    ADD COLUMN contact_email      TEXT,
    ADD COLUMN contact_telephone  TEXT,
    ADD COLUMN code_partenaire    TEXT,
    ADD COLUMN mode_integration   mode_integration NOT NULL DEFAULT 'api',
    ADD COLUMN lien_plateforme    TEXT,
    ADD COLUMN logo_url           TEXT,
    ADD COLUMN couleur_marque     TEXT;

-- Sequence dediee au code de cloisonnement (PART-000001, PART-000002...) :
-- generation atomique cote base, aucune collision possible meme en ecriture concurrente.
CREATE SEQUENCE IF NOT EXISTS partenaire_code_seq START 1;

UPDATE partenaire
   SET code_partenaire = 'PART-' || lpad(nextval('partenaire_code_seq')::text, 6, '0')
 WHERE code_partenaire IS NULL;

ALTER TABLE partenaire
    ALTER COLUMN code_partenaire SET NOT NULL,
    ADD CONSTRAINT uq_partenaire_code UNIQUE (code_partenaire);

COMMENT ON COLUMN partenaire.code_partenaire IS
  'Cle de cloisonnement lisible (distincte de l''UUID technique) utilisee dans les communications avec le partenaire (EF-PRT-06).';

-- Retablit la coherence categorie externe/interne pour les partenaires deja
-- crees avant ce module (seed du module Auth) - toute creation future passe
-- par PartenaireService qui insere la ligne sous-type dans la meme transaction.
INSERT INTO partenaire_externe (id)
SELECT p.id FROM partenaire p
WHERE p.type_partenaire IN ('emf', 'fintech')
  AND NOT EXISTS (SELECT 1 FROM partenaire_externe pe WHERE pe.id = p.id);

INSERT INTO partenaire_interne (id)
SELECT p.id FROM partenaire p
WHERE p.type_partenaire IN ('agence', 'banque')
  AND NOT EXISTS (SELECT 1 FROM partenaire_interne pi WHERE pi.id = p.id);
