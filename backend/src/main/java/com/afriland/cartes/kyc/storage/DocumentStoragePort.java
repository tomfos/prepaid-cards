package com.afriland.cartes.kyc.storage;

import com.afriland.cartes.kyc.TypeDocument;

/**
 * Port d'acces au stockage documentaire a la collecte (EF-DOC). Implemente
 * par {@link MinioDocumentStorageAdapter} (vrai conteneur MinIO S3).
 */
public interface DocumentStoragePort {

    ResultatStockage enregistrer(String codePartenaire, String reference, TypeDocument type, byte[] contenu);

    byte[] lire(String uri);

    /** EF-DOC-05 : purge apres rapatriement confirme vers le NAS, selon la politique de retention. */
    void purger(String uri);
}
