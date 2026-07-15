package com.afriland.cartes.kyc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Historique des transitions de statut d'un dossier KYC (EtapeHistoriqueDossier
 * cote frontend). Portee volontairement etroite (un seul type d'entite),
 * distincte du journal d'audit transverse (module Journal Audit, EF-ADM-03).
 */
@Entity
@Table(name = "dossier_kyc_historique")
@Getter
@Setter
@NoArgsConstructor
public class DossierKycHistorique {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", nullable = false)
    private DossierKyc dossier;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private StatutDossier statut;

    @Column(nullable = false)
    private OffsetDateTime horodatage;

    @Column(nullable = false)
    private String auteur;
}
