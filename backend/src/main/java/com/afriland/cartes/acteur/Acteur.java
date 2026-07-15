package com.afriland.cartes.acteur;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Id;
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
 * Super-classe abstraite ACTEUR (racine commune a CLIENT, PARTENAIRE et
 * UTILISATEUR_INTERNE). Traduite en "class table inheritance" : chaque
 * sous-type a sa propre table dont la cle primaire est aussi cle etrangere
 * vers acteur(id) (association a cle primaire partagee / {@code @MapsId}
 * cote sous-type), plutot qu'un {@code @Inheritance} JPA polymorphe - la
 * navigation entre sous-types se fait explicitement via {@link #typeActeur},
 * exactement comme documente dans le schema SQL d'origine.
 */
@Entity
@Table(name = "acteur")
@Getter
@Setter
@NoArgsConstructor
public class Acteur {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nom;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type_acteur", nullable = false)
    private TypeActeur typeActeur;

    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe;

    @PrePersist
    void avantPersistance() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (creeLe == null) {
            creeLe = OffsetDateTime.now();
        }
    }
}
