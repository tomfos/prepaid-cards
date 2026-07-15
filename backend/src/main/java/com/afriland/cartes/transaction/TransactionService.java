package com.afriland.cartes.transaction;

import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import com.afriland.cartes.kyc.DossierKyc;
import com.afriland.cartes.kyc.DossierKycRepository;
import com.afriland.cartes.realtime.TempsReelService;
import com.afriland.cartes.transaction.dto.CreateTransactionRequest;
import com.afriland.cartes.transaction.dto.TransactionDto;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final DossierKycRepository dossierKycRepository;
    private final TempsReelService tempsReelService;

    @Transactional
    public TransactionDto creer(AuthenticatedUser appelant, CreateTransactionRequest requete) {
        DossierKyc dossier = dossierKycRepository.findById(requete.dossierId())
                .orElseThrow(() -> new RessourceIntrouvableException("Dossier KYC introuvable : " + requete.dossierId()));

        if (appelant.estUnPartenaire() && !dossier.getPartenaire().getId().equals(appelant.partenaireId())) {
            // Meme message que "introuvable" (pas de fuite d'existence croisee - cloisonnement EF-PRT-06).
            throw new RessourceIntrouvableException("Dossier KYC introuvable : " + requete.dossierId());
        }

        TransactionFlux transaction = new TransactionFlux();
        transaction.setReference(requete.reference());
        transaction.setMontant(requete.montant());
        transaction.setMoyen(requete.moyen());
        transaction.setStatut(requete.statut());
        transaction.setHorodatage(OffsetDateTime.now());
        transaction.setDossier(dossier);
        transaction.setPartenaire(dossier.getPartenaire());
        transactionRepository.save(transaction);

        TransactionDto creee = TransactionDto.depuis(transaction);
        tempsReelService.notifierNouvelleTransaction(creee);

        return creee;
    }

    @Transactional(readOnly = true)
    public Page<TransactionDto> lister(
            AuthenticatedUser appelant, UUID partenaireIdDemande, StatutTransaction statut, MoyenPaiement moyen,
            OffsetDateTime debut, OffsetDateTime fin, Pageable pageable) {

        UUID partenaireIdEffectif = appelant.estUnPartenaire() ? appelant.partenaireId() : partenaireIdDemande;

        Specification<TransactionFlux> specification = Specification
                .where(TransactionSpecifications.partenaireEgal(partenaireIdEffectif))
                .and(TransactionSpecifications.statutEgal(statut))
                .and(TransactionSpecifications.moyenEgal(moyen))
                .and(TransactionSpecifications.periode(debut, fin));

        return transactionRepository.findAll(specification, pageable).map(TransactionDto::depuis);
    }

    @Transactional(readOnly = true)
    public TransactionDto obtenir(AuthenticatedUser appelant, UUID id) {
        TransactionFlux transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Transaction introuvable : " + id));
        if (appelant.estUnPartenaire() && !transaction.getPartenaire().getId().equals(appelant.partenaireId())) {
            throw new RessourceIntrouvableException("Transaction introuvable : " + id);
        }
        return TransactionDto.depuis(transaction);
    }
}
