package com.afriland.cartes.partenaire;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** PARTENAIRE_INTERNE (Agence, Banque) : pas de credential API (auth via AD). Table marqueur. */
@Entity
@Table(name = "partenaire_interne")
@Getter
@Setter
@NoArgsConstructor
public class PartenaireInterne {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private Partenaire partenaire;
}
