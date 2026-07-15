package com.afriland.cartes.credential;

import com.afriland.cartes.partenaire.PartenaireExterne;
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
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * CREDENTIAL_API : identifiants d'acces API d'un partenaire externe (App ID,
 * secret, token), cycle de vie propre (EF-TOK). Secret et token ne sont
 * JAMAIS stockes en clair - uniquement hashes + un apercu masque (derniers
 * caracteres) capture a la generation.
 */
@Entity
@Table(name = "credential_api")
@Getter
@Setter
@NoArgsConstructor
public class CredentialApi {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partenaire_externe_id", nullable = false)
    private PartenaireExterne partenaireExterne;

    @Column(name = "app_id", nullable = false, unique = true)
    private String appId;

    @JsonIgnore
    @Column(name = "secret_hache", nullable = false)
    private String secretHache;

    @Column(name = "secret_apercu")
    private String secretApercu;

    @JsonIgnore
    @Column(name = "token_hache")
    private String tokenHache;

    @Column(name = "token_apercu")
    private String tokenApercu;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    @Column(name = "date_expiration", nullable = false)
    private LocalDate dateExpiration;

    @Column(name = "date_revocation")
    private LocalDate dateRevocation;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private StatutCredential statut;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private EnvironnementCredential environnement;

    @Column(name = "derniere_utilisation")
    private OffsetDateTime derniereUtilisation;
}
