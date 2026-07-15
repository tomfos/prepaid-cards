package com.afriland.cartes.notification;

import com.afriland.cartes.acteur.Acteur;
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
 * NOTIFICATION : centre de notifications multicanal (EF-NOT). Le destinataire
 * est un ACTEUR quelconque (client, partenaire ou utilisateur interne) - une
 * seule FK polymorphe, exactement comme concu dans le schema d'origine.
 */
@Entity
@Table(name = "notification")
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Colonne TEXT libre en base - pas un enum Postgres natif. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EvenementNotification evenement;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private CanalNotification canal;

    /** Reference libre vers le gabarit utilise, a titre indicatif seulement. */
    private String gabarit;

    @Column(nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "statut_envoi", nullable = false)
    private StatutEnvoiNotification statutEnvoi;

    @Column(nullable = false)
    private OffsetDateTime horodatage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_id", nullable = false)
    private Acteur destinataire;

    @Column(nullable = false)
    private boolean lu;
}
