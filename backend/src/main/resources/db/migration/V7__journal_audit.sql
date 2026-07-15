-- ============================================================================
-- V7 - Journal Audit
-- Ajout d'un contexte partenaire optionnel : EF-PRT-04 ("consultation de son
-- journal d'activite" par la banque, par partenaire) et le frontend
-- (JournalAudit.partenaireId) exigent de pouvoir filtrer le journal par
-- partenaire concerne, meme quand l'auteur de l'action est un employe (ex.
-- un admin qui suspend un partenaire : l'acteur est l'admin, le partenaire
-- concerne doit rester filtrable).
-- ============================================================================

ALTER TABLE journal_audit
    ADD COLUMN partenaire_id UUID REFERENCES partenaire(id);

CREATE INDEX idx_audit_partenaire ON journal_audit (partenaire_id) WHERE partenaire_id IS NOT NULL;
