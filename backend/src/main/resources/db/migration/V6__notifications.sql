-- ============================================================================
-- V6 - Notifications
-- Le schema d'origine ne porte ni le message rendu (seul gabarit, une simple
-- reference nullable, existe), ni le drapeau lu/non-lu necessaire au centre
-- de notifications in-app (EF-NOT-02). EF-NOT-04 exige des gabarits
-- parametrables par evenement et par canal - aucune table ne les porte.
-- ============================================================================

ALTER TABLE notification
    ADD COLUMN message TEXT NOT NULL,
    ADD COLUMN lu      BOOLEAN NOT NULL DEFAULT false;

COMMENT ON COLUMN notification.gabarit IS
  'Reference libre vers le gabarit utilise (nom/evenement), a titre indicatif - le texte reellement envoye est fige dans la colonne message.';

CREATE TABLE gabarit_notification (
    id        UUID                PRIMARY KEY DEFAULT gen_random_uuid(),
    evenement TEXT                NOT NULL,
    canal     canal_notification  NOT NULL,
    sujet     TEXT,
    corps     TEXT                NOT NULL,
    actif     BOOLEAN             NOT NULL DEFAULT true,
    UNIQUE (evenement, canal)
);

COMMENT ON TABLE gabarit_notification IS
  'EF-NOT-04 : modeles de messages parametrables par evenement et par canal, sans intervention technique. Un evenement/canal sans gabarit actif utilise un message par defaut code cote application.';
