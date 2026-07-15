package com.afriland.cartes.kyc;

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
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * DOSSIER_KYC : pivot central du parcours client. Porte l'index du partenaire
 * d'origine - fondement du cloisonnement (EF-GTW-03, EF-PRT-06) : toute
 * requete partenaire DOIT filtrer sur cette colonne.
 */
@Entity
@Table(name = "dossier_kyc")
@Getter
@Setter
@NoArgsConstructor
public class DossierKyc {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private StatutDossier statut;

    @Column(name = "date_soumission", nullable = false)
    private OffsetDateTime dateSoumission;

    /** Colonne TEXT libre en base - pas un enum Postgres natif. */
    @Enumerated(EnumType.STRING)
    @Column(name = "canal_origine")
    private CanalOrigine canalOrigine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partenaire_id", nullable = false)
    private Partenaire partenaire;

    @Column(name = "motif_rejet")
    private String motifRejet;
}
