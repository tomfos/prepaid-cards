package com.afriland.cartes.transaction;

import com.afriland.cartes.kyc.DossierKyc;
import com.afriland.cartes.partenaire.Partenaire;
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
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * TRANSACTION : carnet de bord des flux, sans jugement de validite ("transaction"
 * est un mot reserve SQL -> table nommee transaction_flux). Pas de module
 * Paiement distinct (decision utilisateur, voir memoire scope_decisions) :
 * cette table est la seule source de verite sur les flux financiers rattaches
 * a un dossier KYC.
 */
@Entity
@Table(name = "transaction_flux")
@Getter
@Setter
@NoArgsConstructor
public class TransactionFlux {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(nullable = false)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private MoyenPaiement moyen;

    /** Colonne TEXT libre en base ("non interprete") - pas un enum Postgres natif. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutTransaction statut;

    @Column(nullable = false)
    private OffsetDateTime horodatage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partenaire_id", nullable = false)
    private Partenaire partenaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", nullable = false)
    private DossierKyc dossier;
}
