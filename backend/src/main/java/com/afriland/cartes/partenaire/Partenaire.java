package com.afriland.cartes.partenaire;

import com.afriland.cartes.acteur.Acteur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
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
 * PARTENAIRE («abstract» dans le diagramme de classes) - FinTech, EMF, agence
 * ou direction interne. La categorie externe/interne se derive de
 * {@link #typePartenaire} (voir {@link CategoriePartenaire}), elle n'est pas
 * stockee pour eviter toute desynchronisation.
 */
@Entity
@Table(name = "partenaire")
@Getter
@Setter
@NoArgsConstructor
public class Partenaire {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.EAGER)
    @MapsId
    @JoinColumn(name = "id")
    private Acteur acteur;

    @Column(name = "raison_sociale", nullable = false)
    private String raisonSociale;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private StatutPartenaire statut;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type_partenaire", nullable = false)
    private TypePartenaire typePartenaire;

    @Column(name = "date_onboarding", nullable = false)
    private LocalDate dateOnboarding;

    @Column(name = "contact_nom")
    private String contactNom;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "contact_telephone")
    private String contactTelephone;

    @Column(name = "code_partenaire", nullable = false, unique = true)
    private String codePartenaire;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "mode_integration", nullable = false)
    private ModeIntegration modeIntegration;

    @Column(name = "lien_plateforme")
    private String lienPlateforme;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "couleur_marque")
    private String couleurMarque;

    public CategoriePartenaire getCategorie() {
        return CategoriePartenaire.depuis(typePartenaire);
    }
}
