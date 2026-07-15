package com.afriland.cartes.utilisateur;

import com.afriland.cartes.partenaire.Partenaire;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * UTILISATEUR_PARTENAIRE : membre de l'espace web d'un partenaire (profils
 * partenaire_admin / partenaire_operateur, §8 du CDC). Absente du schema SQL
 * d'origine - ajoutee en V2__auth.sql car necessaire a l'authentification web
 * des partenaires (distincte de credential_api = auth API programmatique).
 * N'est PAS un ACTEUR : c'est un compte d'acces au portail, pas une entite
 * metier tracee par le journal d'audit polymorphe.
 */
@Entity
@Table(name = "utilisateur_partenaire")
@Getter
@Setter
@NoArgsConstructor
public class UtilisateurPartenaire {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partenaire_id", nullable = false)
    private Partenaire partenaire;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(name = "mot_de_passe_hash", nullable = false)
    private String motDePasseHash;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private RoleUtilisateurPartenaire role;

    @Column(nullable = false)
    private boolean actif = true;

    @Column(name = "date_invitation", nullable = false)
    private OffsetDateTime dateInvitation;

    @Column(name = "dernier_acces")
    private OffsetDateTime dernierAcces;

    @PrePersist
    void avantPersistance() {
        if (dateInvitation == null) {
            dateInvitation = OffsetDateTime.now();
        }
    }
}
