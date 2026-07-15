package com.afriland.cartes.carte;

import com.afriland.cartes.kyc.DossierKyc;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * CARTE : la carte prepayee. REGLE SECURITE PCI (EF-CRT-03) : seuls les blocs
 * 1 et 4 du PAN sont stockes ici. Aucun champ, nulle part dans ce projet, ne
 * porte les blocs 2 et 3 - leur circulation est structurellement impossible,
 * pas seulement une convention d'affichage (voir {@link PanGenerator}).
 */
@Entity
@Table(name = "carte")
@Getter
@Setter
@NoArgsConstructor
public class Carte {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "pan_bloc1", nullable = false, length = 4)
    private String panBloc1;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "pan_bloc4", nullable = false, length = 4)
    private String panBloc4;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private StatutCarte statut;

    @Column(name = "date_activation")
    private LocalDate dateActivation;

    @Column(name = "reference_agent_externe")
    private String referenceAgentExterne;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id", nullable = false)
    private CommandeCartes commande;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", unique = true)
    private DossierKyc dossier;
}
