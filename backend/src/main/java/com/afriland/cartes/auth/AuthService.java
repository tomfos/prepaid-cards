package com.afriland.cartes.auth;

import com.afriland.cartes.auth.dto.LoginResponse;
import com.afriland.cartes.auth.dto.SessionDto;
import com.afriland.cartes.auth.exception.CompteInactifException;
import com.afriland.cartes.auth.exception.InvalidCredentialsException;
import com.afriland.cartes.auth.security.JwtService;
import com.afriland.cartes.partenaire.Partenaire;
import com.afriland.cartes.partenaire.StatutPartenaire;
import com.afriland.cartes.utilisateur.UtilisateurInterne;
import com.afriland.cartes.utilisateur.UtilisateurInterneRepository;
import com.afriland.cartes.utilisateur.UtilisateurPartenaire;
import com.afriland.cartes.utilisateur.UtilisateurPartenaireRepository;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurInterneRepository utilisateurInterneRepository;
    private final UtilisateurPartenaireRepository utilisateurPartenaireRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public LoginResponse loginEmploye(String identifiantAd, String motDePasse) {
        String identifiantNormalise = identifiantAd.trim();
        UtilisateurInterne utilisateur = utilisateurInterneRepository
                .findByIdentifiantAdIgnoreCaseOrEmailIgnoreCase(identifiantNormalise, identifiantNormalise)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(motDePasse, utilisateur.getMotDePasseHash())) {
            throw new InvalidCredentialsException();
        }
        if (!utilisateur.isActif()) {
            throw new CompteInactifException("Ce compte employe a ete desactive.");
        }

        OffsetDateTime maintenant = OffsetDateTime.now();
        utilisateur.setDerniereConnexion(maintenant);

        SessionDto session = SessionDto.pourEmploye(utilisateur, maintenant);
        return new LoginResponse(jwtService.genererToken(session), session);
    }

    @Transactional
    public LoginResponse loginPartenaire(String email, String motDePasse) {
        UtilisateurPartenaire utilisateur = utilisateurPartenaireRepository
                .findByEmailIgnoreCase(email.trim())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(motDePasse, utilisateur.getMotDePasseHash())) {
            throw new InvalidCredentialsException();
        }

        Partenaire partenaire = utilisateur.getPartenaire();
        if (partenaire.getStatut() == StatutPartenaire.suspendu) {
            throw new CompteInactifException("L'acces de votre entreprise a ete suspendu par Afriland First Bank.");
        }
        if (partenaire.getStatut() == StatutPartenaire.supprime || !utilisateur.isActif()) {
            throw new CompteInactifException("Ce compte n'est plus actif.");
        }

        OffsetDateTime maintenant = OffsetDateTime.now();
        utilisateur.setDernierAcces(maintenant);

        SessionDto session = SessionDto.pourPartenaire(utilisateur, partenaire, maintenant);
        return new LoginResponse(jwtService.genererToken(session), session);
    }
}
