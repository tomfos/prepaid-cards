package com.afriland.cartes.kyc;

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
 * DOCUMENT : seule table qui connait le stockage physique (MinIO puis NAS).
 * La base ne stocke jamais le fichier lui-meme (EF-DOC-06) - uniquement URI,
 * empreinte d'integrite et metadonnees.
 */
@Entity
@Table(name = "document")
@Getter
@Setter
@NoArgsConstructor
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private TypeDocument type;

    @Column(name = "uri_minio")
    private String uriMinio;

    @Column(name = "chemin_nas")
    private String cheminNas;

    @Column(nullable = false)
    private String empreinte;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "statut_rapatriement", nullable = false)
    private StatutRapatriement statutRapatriement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", nullable = false)
    private DossierKyc dossier;

    @Column(name = "date_depot", nullable = false)
    private OffsetDateTime dateDepot;

    @Column(name = "date_rapatriement")
    private OffsetDateTime dateRapatriement;

    @Column(name = "taille_ko")
    private Integer tailleKo;

    private String bucket;
}
