-- ============================================================================
-- SCHEMA SQL - Plateforme cartes prepayees (Afriland First Bank)
-- SGBD cible : PostgreSQL 15+
-- Derive du diagramme de classes metier valide (diagramme2_drawio)
-- ============================================================================
-- Regles de traduction appliquees :
--   1. Heritage (ACTEUR, PARTENAIRE)  -> "Class Table Inheritance" :
--      une table par classe, cle primaire de la fille = cle etrangere
--      vers la mere. Choisi parce que NOTIFICATION et JOURNAL_AUDIT
--      referencent ACTEUR de facon polymorphe (une seule FK suffit).
--   2. Enumeration {a, b, c}          -> type ENUM PostgreSQL
--   3. Association 1 -- 0..*          -> FK cote "plusieurs", NOT NULL
--   4. Association 1 -- 0..1          -> FK UNIQUE cote "0..1"
--   5. Association 1 -- 1..*          -> FK NOT NULL cote "plusieurs"
--      (le "au moins un document par dossier" est une regle applicative :
--       SQL ne sait pas l'imposer sans trigger, voir note en fin de fichier)
-- ============================================================================

BEGIN;

-- ----------------------------------------------------------------------------
-- 0. EXTENSIONS
-- ----------------------------------------------------------------------------
CREATE EXTENSION IF NOT EXISTS "pgcrypto";   -- pour gen_random_uuid()

-- ----------------------------------------------------------------------------
-- 1. TYPES ENUMERES (traduction directe des {a, b, c} du diagramme)
-- ----------------------------------------------------------------------------
CREATE TYPE type_acteur            AS ENUM ('client', 'partenaire', 'utilisateur_interne');
CREATE TYPE statut_partenaire      AS ENUM ('actif', 'suspendu', 'supprime');
CREATE TYPE type_partenaire        AS ENUM ('emf', 'fintech', 'agence', 'banque');
CREATE TYPE role_utilisateur       AS ENUM ('admin', 'gestionnaire', 'agent', 'comptable', 'lecture_seule');
CREATE TYPE statut_dossier         AS ENUM ('soumis', 'paye');
CREATE TYPE type_document          AS ENUM ('selfie', 'cni_recto', 'cni_verso', 'recu');
CREATE TYPE statut_rapatriement    AS ENUM ('en_attente', 'rapatrie');
CREATE TYPE statut_credential      AS ENUM ('actif', 'expire', 'revoque');
CREATE TYPE statut_commande        AS ENUM ('en_cours', 'livree', 'annulee');
CREATE TYPE statut_carte           AS ENUM ('commandee', 'activee', 'bloquee');
CREATE TYPE moyen_paiement         AS ENUM ('om', 'momo', 'sara');
CREATE TYPE canal_notification     AS ENUM ('email', 'sms', 'in_app');
CREATE TYPE statut_envoi           AS ENUM ('en_attente', 'envoyee', 'echouee');

-- ----------------------------------------------------------------------------
-- 2. HIERARCHIE ACTEUR (classe abstraite -> table mere)
-- ----------------------------------------------------------------------------

-- «abstract» ACTEUR : jamais instanciee seule cote applicatif.
-- La colonne type_acteur permet de savoir vers quelle table fille naviguer.
CREATE TABLE acteur (
    id           UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    nom          TEXT         NOT NULL,
    type_acteur  type_acteur  NOT NULL,
    cree_le      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

COMMENT ON TABLE acteur IS
  'Super-classe abstraite. Une ligne ici = exactement une ligne dans client, partenaire OU utilisateur_interne.';

-- CLIENT (herite d''ACTEUR) : la personne physique qui achete une carte
CREATE TABLE client (
    id          UUID  PRIMARY KEY REFERENCES acteur(id) ON DELETE CASCADE,
    prenom      TEXT  NOT NULL,
    numero_cni  TEXT  NOT NULL UNIQUE,
    telephone   TEXT  NOT NULL,
    email       TEXT
);

CREATE INDEX idx_client_numero_cni ON client (numero_cni);  -- recherche rapide par CNI (exigence CDC)

-- «abstract» PARTENAIRE (herite d''ACTEUR)
CREATE TABLE partenaire (
    id               UUID               PRIMARY KEY REFERENCES acteur(id) ON DELETE CASCADE,
    raison_sociale   TEXT               NOT NULL,
    contacts         TEXT,
    statut           statut_partenaire  NOT NULL DEFAULT 'actif',
    type_partenaire  type_partenaire    NOT NULL,   -- discrimine externe/interne + sous-type metier
    date_onboarding  DATE               NOT NULL DEFAULT CURRENT_DATE
);

CREATE INDEX idx_partenaire_statut ON partenaire (statut);

-- PARTENAIRE_EXTERNE (EMF, FinTech) : porte la relation vers credential_api
CREATE TABLE partenaire_externe (
    id  UUID  PRIMARY KEY REFERENCES partenaire(id) ON DELETE CASCADE
);

-- PARTENAIRE_INTERNE (Agence, Banque) : pas de credential API (auth via AD)
CREATE TABLE partenaire_interne (
    id  UUID  PRIMARY KEY REFERENCES partenaire(id) ON DELETE CASCADE
);

-- UTILISATEUR_INTERNE (herite d''ACTEUR) : employe de la banque
CREATE TABLE utilisateur_interne (
    id              UUID              PRIMARY KEY REFERENCES acteur(id) ON DELETE CASCADE,
    identifiant_ad  TEXT              NOT NULL UNIQUE,  -- lien Active Directory
    role            role_utilisateur  NOT NULL DEFAULT 'lecture_seule'
);

-- ----------------------------------------------------------------------------
-- 3. COEUR METIER
-- ----------------------------------------------------------------------------

-- DOSSIER_KYC : pivot central du parcours client
-- Associations traduites :
--   CLIENT     1 -- 0..* DOSSIER_KYC  (soumet)   -> client_id NOT NULL
--   PARTENAIRE 1 -- 0..* DOSSIER_KYC  (origine)  -> partenaire_id NOT NULL
CREATE TABLE dossier_kyc (
    id               UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    reference        TEXT            NOT NULL UNIQUE,
    statut           statut_dossier  NOT NULL DEFAULT 'soumis',
    date_soumission  TIMESTAMPTZ     NOT NULL DEFAULT now(),
    canal_origine    TEXT,
    client_id        UUID            NOT NULL REFERENCES client(id),
    partenaire_id    UUID            NOT NULL REFERENCES partenaire(id)
);

CREATE INDEX idx_dossier_client     ON dossier_kyc (client_id);
CREATE INDEX idx_dossier_partenaire ON dossier_kyc (partenaire_id);   -- cloisonnement : filtre systematique
CREATE INDEX idx_dossier_statut     ON dossier_kyc (statut);
CREATE INDEX idx_dossier_reference  ON dossier_kyc (reference);

COMMENT ON COLUMN dossier_kyc.partenaire_id IS
  'Index du partenaire d''origine - base du cloisonnement : toute requete partenaire DOIT filtrer sur cette colonne.';

-- DOCUMENT : seule table qui connait le stockage physique (MinIO puis NAS)
-- Association : DOSSIER_KYC 1 -- 1..* DOCUMENT (contient) -> dossier_id NOT NULL
CREATE TABLE document (
    id                   UUID                 PRIMARY KEY DEFAULT gen_random_uuid(),
    type                 type_document        NOT NULL,
    uri_minio            TEXT,                          -- reference temporaire (purgeable apres rapatriement)
    chemin_nas           TEXT,                          -- chemin definitif, renseigne apres rapatriement
    empreinte            TEXT                 NOT NULL, -- SHA-256, calculee avant tout transfert
    statut_rapatriement  statut_rapatriement  NOT NULL DEFAULT 'en_attente',
    dossier_id           UUID                 NOT NULL REFERENCES dossier_kyc(id) ON DELETE CASCADE,

    -- coherence : un document rapatrie doit avoir un chemin NAS
    CONSTRAINT chk_document_rapatrie
        CHECK (statut_rapatriement <> 'rapatrie' OR chemin_nas IS NOT NULL)
);

CREATE INDEX idx_document_dossier      ON document (dossier_id);
CREATE INDEX idx_document_rapatriement ON document (statut_rapatriement)
    WHERE statut_rapatriement = 'en_attente';   -- index partiel : le job de rapatriement ne lit que ca

-- COMMANDE_CARTES : lot de cartes commande par un partenaire
-- Association : PARTENAIRE 1 -- 0..* COMMANDE_CARTES (passe)
CREATE TABLE commande_cartes (
    id             UUID             PRIMARY KEY DEFAULT gen_random_uuid(),
    quantite       INTEGER          NOT NULL CHECK (quantite > 0),
    date_commande  DATE             NOT NULL DEFAULT CURRENT_DATE,
    statut         statut_commande  NOT NULL DEFAULT 'en_cours',
    partenaire_id  UUID             NOT NULL REFERENCES partenaire(id)
);

CREATE INDEX idx_commande_partenaire ON commande_cartes (partenaire_id);

-- CARTE : la carte prepayee. REGLE PAN : uniquement blocs 1 et 4, JAMAIS 2 et 3.
-- Associations :
--   DOSSIER_KYC     1 -- 0..1 CARTE (genere)   -> dossier_id UNIQUE, NULL tant que pas de carte
--   COMMANDE_CARTES 1 -- 0..* CARTE (contient) -> commande_id NOT NULL
CREATE TABLE carte (
    id                       UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    pan_bloc1                CHAR(4)       NOT NULL CHECK (pan_bloc1 ~ '^[0-9]{4}$'),
    pan_bloc4                CHAR(4)       NOT NULL CHECK (pan_bloc4 ~ '^[0-9]{4}$'),
    statut                   statut_carte  NOT NULL DEFAULT 'commandee',
    date_activation          DATE,
    reference_agent_externe  TEXT,          -- trace AgentPortal, simple texte (systeme externe)
    commande_id              UUID          NOT NULL REFERENCES commande_cartes(id),
    dossier_id               UUID          UNIQUE REFERENCES dossier_kyc(id),  -- 0..1 : nullable + unique

    -- coherence : une carte activee doit avoir une date d'activation et un dossier
    CONSTRAINT chk_carte_activee
        CHECK (statut <> 'activee' OR (date_activation IS NOT NULL AND dossier_id IS NOT NULL))
);

CREATE INDEX idx_carte_commande ON carte (commande_id);
CREATE INDEX idx_carte_statut   ON carte (statut);

COMMENT ON TABLE carte IS
  'REGLE SECURITE PCI : seuls les blocs 1 et 4 du PAN sont stockes. Les blocs 2 et 3 ne doivent JAMAIS transiter vers le backend ni etre stockes ou logges.';

-- TRANSACTION : carnet de bord des flux, sans jugement de validite
-- ("transaction" est un mot reserve SQL -> table nommee transaction_flux)
-- Associations :
--   PARTENAIRE  1 -- 0..* TRANSACTION (genere)
--   DOSSIER_KYC 1 -- 0..* TRANSACTION (concerne)
CREATE TABLE transaction_flux (
    id             UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    reference      TEXT            NOT NULL UNIQUE,
    montant        NUMERIC(15,2)   NOT NULL CHECK (montant >= 0),
    moyen          moyen_paiement  NOT NULL,
    statut         TEXT            NOT NULL,       -- statut recu du systeme de paiement externe, non interprete
    horodatage     TIMESTAMPTZ     NOT NULL DEFAULT now(),
    partenaire_id  UUID            NOT NULL REFERENCES partenaire(id),
    dossier_id     UUID            NOT NULL REFERENCES dossier_kyc(id)
);

-- Volume vise : millions de lignes -> index penses pour le dashboard temps reel
CREATE INDEX idx_transaction_partenaire_date ON transaction_flux (partenaire_id, horodatage DESC);
CREATE INDEX idx_transaction_dossier         ON transaction_flux (dossier_id);
CREATE INDEX idx_transaction_horodatage      ON transaction_flux (horodatage DESC);

-- CREDENTIAL_API : identifiants d''acces API, cycle de vie propre
-- Association : PARTENAIRE_EXTERNE 1 -- 0..* CREDENTIAL_API (possede)
CREATE TABLE credential_api (
    id                     UUID               PRIMARY KEY DEFAULT gen_random_uuid(),
    app_id                 TEXT               NOT NULL UNIQUE,
    secret_hache           TEXT               NOT NULL,   -- JAMAIS le secret en clair
    token                  TEXT,
    date_emission          DATE               NOT NULL DEFAULT CURRENT_DATE,
    date_expiration        DATE               NOT NULL,
    date_revocation        DATE,
    statut                 statut_credential  NOT NULL DEFAULT 'actif',
    partenaire_externe_id  UUID               NOT NULL REFERENCES partenaire_externe(id) ON DELETE CASCADE,

    CONSTRAINT chk_credential_dates      CHECK (date_expiration > date_emission),
    CONSTRAINT chk_credential_revocation CHECK (statut <> 'revoque' OR date_revocation IS NOT NULL)
);

CREATE INDEX idx_credential_partenaire ON credential_api (partenaire_externe_id);
CREATE INDEX idx_credential_statut     ON credential_api (statut) WHERE statut = 'actif';

-- ----------------------------------------------------------------------------
-- 4. TRACABILITE (les deux tables reliees a ACTEUR - c'est ici que
--    l'abstraction paie : une seule FK au lieu de trois)
-- ----------------------------------------------------------------------------

-- NOTIFICATION
-- Association : ACTEUR 1 -- 0..* NOTIFICATION (destinataire)
CREATE TABLE notification (
    id               UUID                PRIMARY KEY DEFAULT gen_random_uuid(),
    evenement        TEXT                NOT NULL,
    canal            canal_notification  NOT NULL,
    gabarit          TEXT,
    statut_envoi     statut_envoi        NOT NULL DEFAULT 'en_attente',
    horodatage       TIMESTAMPTZ         NOT NULL DEFAULT now(),
    destinataire_id  UUID                NOT NULL REFERENCES acteur(id)
);

CREATE INDEX idx_notification_destinataire ON notification (destinataire_id);
CREATE INDEX idx_notification_statut       ON notification (statut_envoi) WHERE statut_envoi = 'en_attente';

-- JOURNAL_AUDIT : trace immuable (conservation 5 ans, exigence CDC)
-- Association : ACTEUR 1 -- 0..* JOURNAL_AUDIT (acteur)
CREATE TABLE journal_audit (
    id                UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    action            TEXT         NOT NULL,
    entite_concernee  TEXT         NOT NULL,
    horodatage        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    detail            JSONB,        -- ancienne/nouvelle valeur, contexte libre
    acteur_id         UUID         NOT NULL REFERENCES acteur(id)
);

CREATE INDEX idx_audit_acteur     ON journal_audit (acteur_id);
CREATE INDEX idx_audit_horodatage ON journal_audit (horodatage DESC);
CREATE INDEX idx_audit_entite     ON journal_audit (entite_concernee);

-- Immutabilite : personne ne modifie ni ne supprime une entree d'audit
REVOKE UPDATE, DELETE ON journal_audit FROM PUBLIC;

COMMIT;

-- ============================================================================
-- NOTES D'IMPLEMENTATION (a lire avant la mise en production)
-- ============================================================================
-- 1. "1..*" DOSSIER_KYC->DOCUMENT : SQL ne peut pas garantir "au moins un
--    document par dossier" par une simple contrainte (probleme de l'oeuf et
--    la poule a l'insertion). A imposer cote applicatif : creer le dossier
--    et son premier document dans la MEME transaction SQL.
--
-- 2. Heritage : l'unicite "une ligne acteur = une seule fille" n'est pas
--    imposable par contrainte standard. A garantir cote applicatif (toujours
--    inserer acteur + fille dans la meme transaction) ou par trigger si besoin.
--
-- 3. Volumetrie transaction_flux : au-dela de quelques dizaines de millions
--    de lignes, envisager le partitionnement natif PostgreSQL par plage de
--    date (PARTITION BY RANGE (horodatage)) - prevu mais pas active ici pour
--    garder le schema simple au demarrage. PgBouncer gere les connexions,
--    pas le volume de lignes : les deux sujets sont complementaires.
--
-- 4. journal_audit.detail en JSONB : permet de stocker ancienne/nouvelle
--    valeur sans multiplier les colonnes. Indexable avec GIN si des requetes
--    de recherche dans le detail deviennent necessaires.
--
-- 5. Purge MinIO : uri_minio peut etre mis a NULL apres rapatriement confirme
--    et purge effective - le chemin NAS devient alors la seule reference.
-- ============================================================================
