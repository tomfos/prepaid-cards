package com.afriland.cartes.rapatriement;

import com.afriland.cartes.kyc.TypeDocument;
import java.time.LocalDate;

/**
 * Port d'acces au NAS (Network Attached Storage) d'archivage (EF-DOC-03/04).
 * Aucune image Docker "NAS reel" n'existe (contrairement a MinIO pour le S3) :
 * {@link LocalDiskNasStorageAdapter} ecrit sur un repertoire monte, ce qui
 * represente fidelement un partage reseau SMB/NFS du point de vue de
 * l'application (qui ne voit jamais qu'un chemin de fichiers, jamais le
 * protocole reseau sous-jacent).
 */
public interface NasStoragePort {

    /** @return le chemin NAS definitif (EF-DOC-04 : Partenaire -> Annee -> Mois -> Dossier -> Documents). */
    String archiver(String codePartenaire, String reference, TypeDocument type, byte[] contenu, LocalDate dateDepot);
}
