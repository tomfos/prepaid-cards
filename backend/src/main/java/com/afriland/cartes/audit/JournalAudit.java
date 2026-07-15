package com.afriland.cartes.audit;

import com.afriland.cartes.acteur.Acteur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * JOURNAL_AUDIT : trace infalsifiable de toute action sensible (EF-ADM-03),
 * conservee au moins 5 ans (§12.3). Aucun endpoint de modification/suppression
 * n'existe cote API - l'immutabilite est en plus imposee au niveau base
 * (REVOKE UPDATE, DELETE ... FROM PUBLIC, V1__init_schema.sql).
 */
@Entity
@Table(name = "journal_audit")
@Getter
@Setter
@NoArgsConstructor
public class JournalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String action;

    @Column(name = "entite_concernee", nullable = false)
    private String entiteConcernee;

    @Column(nullable = false)
    private OffsetDateTime horodatage;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> detail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acteur_id", nullable = false)
    private Acteur acteur;

    /** Contexte optionnel (EF-PRT-04) - pas mappe en relation pour ne pas coupler ce module a Partenaire. */
    @Column(name = "partenaire_id")
    private UUID partenaireId;
}
