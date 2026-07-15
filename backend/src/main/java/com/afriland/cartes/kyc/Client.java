package com.afriland.cartes.kyc;

import com.afriland.cartes.acteur.Acteur;
import jakarta.persistence.Column;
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

/** CLIENT (herite d'ACTEUR) : la personne physique qui achete une carte prepayee. */
@Entity
@Table(name = "client")
@Getter
@Setter
@NoArgsConstructor
public class Client {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.EAGER)
    @MapsId
    @JoinColumn(name = "id")
    private Acteur acteur;

    @Column(nullable = false)
    private String prenom;

    @Column(name = "numero_cni", nullable = false, unique = true)
    private String numeroCni;

    @Column(nullable = false)
    private String telephone;

    private String email;
}
