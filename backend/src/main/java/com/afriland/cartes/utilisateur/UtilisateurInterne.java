package com.afriland.cartes.utilisateur;

import com.afriland.cartes.acteur.Acteur;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * UTILISATEUR_INTERNE (herite d'ACTEUR) : employe de la banque.
 * {@code motDePasseHash} est un stand-in de developpement en attendant le
 * raccordement reel a l'Active Directory (EF-ADM-01) - voir V2__auth.sql.
 */
@Entity
@Table(name = "utilisateur_interne")
@Getter
@Setter
@NoArgsConstructor
public class UtilisateurInterne {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.EAGER)
    @MapsId
    @JoinColumn(name = "id")
    private Acteur acteur;

    @Column(name = "identifiant_ad", nullable = false, unique = true)
    private String identifiantAd;

    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private RoleUtilisateur role;

    @JsonIgnore
    @Column(name = "mot_de_passe_hash", nullable = false)
    private String motDePasseHash;

    @Column(nullable = false)
    private boolean actif = true;

    @Column(name = "agence_ou_direction")
    private String agenceOuDirection;

    @Column(name = "derniere_connexion")
    private OffsetDateTime derniereConnexion;
}
