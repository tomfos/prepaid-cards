-- ============================================================================
-- V4 - Credential API / Tokens
-- Le schema d'origine stocke la colonne "token" en clair. Le CDC (§12.1
-- Securite) est pourtant explicite : "Secrets et tokens partenaires stockes
-- haches/chiffres, jamais en clair". On corrige donc ici en la transformant
-- en hash, avec un "apercu" (derniers caracteres, captures uniquement a la
-- generation) pour l'affichage masque (EF-TOK-02), exactement comme
-- secret_hache/secret_apercu.
-- ============================================================================

CREATE TYPE environnement_credential AS ENUM ('production', 'test');

ALTER TABLE credential_api
    RENAME COLUMN token TO token_hache;

ALTER TABLE credential_api
    ADD COLUMN secret_apercu        TEXT,
    ADD COLUMN token_apercu         TEXT,
    ADD COLUMN environnement        environnement_credential NOT NULL DEFAULT 'production',
    ADD COLUMN derniere_utilisation TIMESTAMPTZ;

COMMENT ON COLUMN credential_api.token_hache IS
  'Token hache (jamais en clair - CDC §12.1). Seul token_apercu (derniers caracteres, captures a la generation) est conserve en clair pour affichage masque.';

COMMENT ON COLUMN credential_api.secret_apercu IS
  'Derniers caracteres du secret en clair, captures uniquement a la generation - le secret complet n''est jamais recuperable ensuite (EF-TOK-02).';

COMMENT ON COLUMN credential_api.derniere_utilisation IS
  'Mise a jour par la gateway a chaque appel API authentifie par ce credential (EF-TOK-01) - non alimentee tant que le module Gateway n''est pas branche.';
