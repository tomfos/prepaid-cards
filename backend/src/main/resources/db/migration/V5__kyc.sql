-- ============================================================================
-- V5 - KYC (Client, Dossier, Document)
-- Le schema d'origine ne porte que 2 des 4 statuts de dossier necessaires
-- (statut_dossier : 'soumis','paye' -> il manque 'active' et 'rejete', tous
-- deux utilises par le frontend et le parcours EF-KYC), et 2 des 3 statuts de
-- rapatriement ('echec' manque, pourtant explicitement requis par EF-DOC-07).
-- Aucun historique de statut n'est prevu (EtapeHistoriqueDossier cote
-- frontend) ; document n'a ni date de depot, ni date de rapatriement, ni
-- taille, ni bucket, tous necessaires a l'affichage EF-DOC.
-- ============================================================================

ALTER TYPE statut_dossier ADD VALUE IF NOT EXISTS 'active';
ALTER TYPE statut_dossier ADD VALUE IF NOT EXISTS 'rejete';
ALTER TYPE statut_rapatriement ADD VALUE IF NOT EXISTS 'echec';

ALTER TABLE dossier_kyc
    ADD COLUMN motif_rejet TEXT;

CREATE SEQUENCE IF NOT EXISTS dossier_kyc_reference_seq START 1;

-- Historique des transitions de statut d'UN dossier (soumis -> paye -> active,
-- ou soumis -> rejete). Portee volontairement etroite (un seul type d'entite),
-- distincte du journal d'audit transverse (module Journal Audit) qui trace
-- toutes les actions sensibles de la plateforme.
CREATE TABLE dossier_kyc_historique (
    id          UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    dossier_id  UUID           NOT NULL REFERENCES dossier_kyc(id) ON DELETE CASCADE,
    statut      statut_dossier NOT NULL,
    horodatage  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    auteur      TEXT           NOT NULL
);

CREATE INDEX idx_dossier_historique_dossier ON dossier_kyc_historique (dossier_id, horodatage);

ALTER TABLE document
    ADD COLUMN date_depot        TIMESTAMPTZ NOT NULL DEFAULT now(),
    ADD COLUMN date_rapatriement TIMESTAMPTZ,
    ADD COLUMN taille_ko         INTEGER,
    ADD COLUMN bucket            TEXT;

COMMENT ON COLUMN document.bucket IS
  'Bucket MinIO logique (kyc-{code-partenaire}) - denormalise pour affichage direct (EF-DOC-01), egalement deductible de uri_minio.';
