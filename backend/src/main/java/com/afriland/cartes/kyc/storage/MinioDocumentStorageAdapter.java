package com.afriland.cartes.kyc.storage;

import com.afriland.cartes.kyc.TypeDocument;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * EF-DOC-01/02 : documents KYC deposes dans MinIO des la collecte, organises
 * en buckets par partenaire ({@code kyc-{code-partenaire}}) et prefixe
 * {annee}/{mois}/{reference-dossier}/. Un vrai conteneur MinIO (docker-compose),
 * pas un stub - remplace {@code LocalDiskDocumentStorageAdapter} du module KYC.
 */
@Component
public class MinioDocumentStorageAdapter implements DocumentStoragePort {

    private final MinioClient minioClient;

    public MinioDocumentStorageAdapter(
            @Value("${app.minio.endpoint}") String endpoint,
            @Value("${app.minio.access-key}") String accessKey,
            @Value("${app.minio.secret-key}") String secretKey) {
        this.minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }

    @Override
    public ResultatStockage enregistrer(String codePartenaire, String reference, TypeDocument type, byte[] contenu) {
        String bucket = "kyc-" + codePartenaire.toLowerCase();
        assurerBucket(bucket);

        LocalDate maintenant = LocalDate.now();
        String cle = maintenant.getYear() + "/" + String.format("%02d", maintenant.getMonthValue()) + "/" + reference + "/" + type.name() + ".jpg";

        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(cle)
                    .stream(new ByteArrayInputStream(contenu), contenu.length, -1)
                    .contentType("image/jpeg")
                    .build());
        } catch (Exception e) {
            throw new StockageDocumentException("Impossible d'ecrire le document " + type + " dans MinIO (bucket " + bucket + ").", e);
        }

        return new ResultatStockage("s3://" + bucket + "/" + cle, bucket, Empreinte.calculer(contenu), contenu.length);
    }

    @Override
    public byte[] lire(String uri) {
        String[] bucketEtCle = analyserUri(uri);
        try (InputStream flux = minioClient.getObject(GetObjectArgs.builder().bucket(bucketEtCle[0]).object(bucketEtCle[1]).build())) {
            return flux.readAllBytes();
        } catch (Exception e) {
            throw new StockageDocumentException("Impossible de lire le document a l'URI " + uri + " dans MinIO.", e);
        }
    }

    @Override
    public void purger(String uri) {
        String[] bucketEtCle = analyserUri(uri);
        try {
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucketEtCle[0]).object(bucketEtCle[1]).build());
        } catch (Exception e) {
            throw new StockageDocumentException("Impossible de purger le document a l'URI " + uri + " dans MinIO.", e);
        }
    }

    private void assurerBucket(String bucket) {
        try {
            boolean existe = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!existe) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
        } catch (Exception e) {
            throw new StockageDocumentException("Impossible de verifier/creer le bucket MinIO " + bucket + ".", e);
        }
    }

    private String[] analyserUri(String uri) {
        String sansPrefixe = uri.replaceFirst("^s3://", "");
        int indexSeparateur = sansPrefixe.indexOf('/');
        return new String[] {sansPrefixe.substring(0, indexSeparateur), sansPrefixe.substring(indexSeparateur + 1)};
    }
}
