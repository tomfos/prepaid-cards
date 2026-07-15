-- ============================================================================
-- V2 - Authentification
-- Le schema d'origine (V1) ne prevoit ni mot de passe pour utilisateur_interne
-- (authentification reelle prevue via Active Directory / SSO, EF-ADM-01), ni
-- de table pour les utilisateurs de l'espace partenaire (necessaire pour que
-- les profils "Partenaire - administrateur" / "Partenaire - operateur" du CDC
-- §8 se connectent au portail web - distinct de credential_api qui sert
-- l'authentification programmatique des API partenaires).
--
-- En attendant le raccordement reel a l'AD, on ajoute un mot de passe local
-- (BCrypt) pour utilisateur_interne, isole derriere une seule colonne afin de
-- pouvoir la retirer sans douleur le jour ou le SSO AD est branche.
-- ============================================================================

ALTER TABLE utilisateur_interne
    ADD COLUMN mot_de_passe_hash    TEXT        NOT NULL,
    ADD COLUMN email                TEXT        NOT NULL,
    ADD COLUMN actif                BOOLEAN     NOT NULL DEFAULT true,
    ADD COLUMN agence_ou_direction  TEXT,
    ADD COLUMN derniere_connexion   TIMESTAMPTZ;

ALTER TABLE utilisateur_interne
    ADD CONSTRAINT uq_utilisateur_interne_email UNIQUE (email);

COMMENT ON COLUMN utilisateur_interne.mot_de_passe_hash IS
  'Stand-in de developpement (BCrypt) en attendant le raccordement reel a l''Active Directory / LDAP (EF-ADM-01). A retirer une fois le SSO AD branche.';

CREATE TYPE role_utilisateur_partenaire AS ENUM ('partenaire_admin', 'partenaire_operateur');

-- UTILISATEUR_PARTENAIRE : absent du schema d'origine. Porte l'authentification
-- web des membres de l'espace partenaire (§8 du CDC), distincte de
-- credential_api (App ID/secret/token = authentification programmatique API).
CREATE TABLE utilisateur_partenaire (
    id                 UUID                          PRIMARY KEY DEFAULT gen_random_uuid(),
    partenaire_id      UUID                          NOT NULL REFERENCES partenaire(id) ON DELETE CASCADE,
    nom                TEXT                          NOT NULL,
    email              TEXT                          NOT NULL UNIQUE,
    mot_de_passe_hash  TEXT                          NOT NULL,
    role               role_utilisateur_partenaire   NOT NULL DEFAULT 'partenaire_operateur',
    actif              BOOLEAN                       NOT NULL DEFAULT true,
    date_invitation    TIMESTAMPTZ                   NOT NULL DEFAULT now(),
    dernier_acces      TIMESTAMPTZ
);

CREATE INDEX idx_utilisateur_partenaire_partenaire ON utilisateur_partenaire (partenaire_id);
CREATE INDEX idx_utilisateur_partenaire_email      ON utilisateur_partenaire (email);

COMMENT ON TABLE utilisateur_partenaire IS
  'Utilisateur de l''espace web d''un partenaire (profils partenaire_admin / partenaire_operateur, §8 du CDC). Ajoutee car absente du schema SQL d''origine.';
