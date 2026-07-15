package com.afriland.cartes.rapatriement;

import com.afriland.cartes.kyc.TypeDocument;
import com.afriland.cartes.kyc.storage.StockageDocumentException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LocalDiskNasStorageAdapter implements NasStoragePort {

    @Value("${app.storage.nas-path}")
    private String cheminBase;

    @Override
    public String archiver(String codePartenaire, String reference, TypeDocument type, byte[] contenu, LocalDate dateDepot) {
        String annee = String.valueOf(dateDepot.getYear());
        String mois = String.format("%02d", dateDepot.getMonthValue());

        try {
            Path repertoire = Path.of(cheminBase, codePartenaire, annee, mois, reference);
            Files.createDirectories(repertoire);
            Files.write(repertoire.resolve(type.name() + ".jpg"), contenu);
        } catch (IOException e) {
            throw new StockageDocumentException("Impossible d'archiver le document " + type + " vers le NAS (partenaire " + codePartenaire + ").", e);
        }

        return "/mnt/nas/" + codePartenaire + "/" + annee + "/" + mois + "/" + reference + "/" + type.name() + ".jpg";
    }
}
