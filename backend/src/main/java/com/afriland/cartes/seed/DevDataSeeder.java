package com.afriland.cartes.seed;

import com.afriland.cartes.acteur.Acteur;
import com.afriland.cartes.acteur.ActeurRepository;
import com.afriland.cartes.acteur.TypeActeur;
import com.afriland.cartes.auth.ProfilConnexion;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import com.afriland.cartes.partenaire.ModeIntegration;
import com.afriland.cartes.partenaire.PartenaireRepository;
import com.afriland.cartes.partenaire.PartenaireService;
import com.afriland.cartes.partenaire.StatutPartenaire;
import com.afriland.cartes.partenaire.TypePartenaire;
import com.afriland.cartes.partenaire.dto.CreatePartenaireRequest;
import com.afriland.cartes.partenaire.dto.PartenaireCreeDto;
import com.afriland.cartes.utilisateur.RoleUtilisateur;
import com.afriland.cartes.utilisateur.RoleUtilisateurPartenaire;
import com.afriland.cartes.utilisateur.UtilisateurInterne;
import com.afriland.cartes.utilisateur.UtilisateurInterneRepository;
import com.afriland.cartes.utilisateur.UtilisateurPartenaire;
import com.afriland.cartes.utilisateur.UtilisateurPartenaireRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Jette des comptes de demonstration au premier demarrage (base vide), pour
 * pouvoir tester /auth/login/* immediatement. A desactiver (app.seed-dev-data
 * = false) des qu'un environnement de recette/production est envisage : ce
 * n'est PAS le mecanisme d'onboarding reel des partenaires (module Partenaires)
 * ni de creation des employes (module Utilisateurs).
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DevDataSeeder implements ApplicationRunner {

    private static final String MOT_DE_PASSE_DEMO = "Password123!";

    private final ActeurRepository acteurRepository;
    private final UtilisateurInterneRepository utilisateurInterneRepository;
    private final PartenaireRepository partenaireRepository;
    private final PartenaireService partenaireService;
    private final UtilisateurPartenaireRepository utilisateurPartenaireRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed-dev-data:true}")
    private boolean seedActive;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedActive || utilisateurInterneRepository.count() > 0) {
            return;
        }

        log.warn("=== Seed de donnees de developpement actif (app.seed-dev-data=true) ===");
        log.warn("Mot de passe de TOUS les comptes de demonstration : {}", MOT_DE_PASSE_DEMO);
        log.warn("A desactiver en dehors d'un poste de developpement local.");

        UtilisateurInterne admin = creerEmploye("Alain Tchoupo", "a.tchoupo", "a.tchoupo@afrilandfirstbank.com", RoleUtilisateur.admin);
        creerEmploye("Marie Ngo", "m.ngo", "m.ngo@afrilandfirstbank.com", RoleUtilisateur.gestionnaire);
        creerEmploye("Paul Eyenga", "p.eyenga", "p.eyenga@afrilandfirstbank.com", RoleUtilisateur.agent);
        creerEmploye("Sarah Fouda", "s.fouda", "s.fouda@afrilandfirstbank.com", RoleUtilisateur.comptable);
        creerEmploye("Jean Ateba", "j.ateba", "j.ateba@afrilandfirstbank.com", RoleUtilisateur.lecture_seule);

        // Auteur syntetique pour attribuer les actions du seed dans le journal d'audit (EF-ADM-03).
        AuthenticatedUser appelantSeed = new AuthenticatedUser(
                admin.getId(), ProfilConnexion.utilisateur_interne, "Seed automatique", admin.getIdentifiantAd(),
                admin.getRole(), null, null, List.of(), Instant.now());

        creerPartenaireDeTest(appelantSeed,
                "Kola FinTech", TypePartenaire.fintech, StatutPartenaire.actif,
                "admin@kolafintech.cm", "Amadou Kola");
        creerPartenaireDeTest(appelantSeed,
                "MicroCred EMF", TypePartenaire.emf, StatutPartenaire.suspendu,
                "admin@microcred.cm", "Beatrice Owona");

        log.warn("=== Comptes de demonstration crees : voir README pour la liste complete ===");
    }

    private UtilisateurInterne creerEmploye(String nom, String identifiantAd, String email, RoleUtilisateur role) {
        Acteur acteur = new Acteur();
        acteur.setNom(nom);
        acteur.setTypeActeur(TypeActeur.utilisateur_interne);
        acteurRepository.save(acteur);

        UtilisateurInterne utilisateur = new UtilisateurInterne();
        utilisateur.setActeur(acteur);
        utilisateur.setIdentifiantAd(identifiantAd);
        utilisateur.setEmail(email);
        utilisateur.setRole(role);
        utilisateur.setActif(true);
        utilisateur.setMotDePasseHash(passwordEncoder.encode(MOT_DE_PASSE_DEMO));
        utilisateurInterneRepository.save(utilisateur);
        return utilisateur;
    }

    /** Delegue a PartenaireService (code de cloisonnement, ligne sous-type externe/interne, audit...). */
    private void creerPartenaireDeTest(
            AuthenticatedUser appelantSeed, String raisonSociale, TypePartenaire type,
            StatutPartenaire statutSouhaite, String emailAdmin, String nomAdmin) {
        CreatePartenaireRequest requete = new CreatePartenaireRequest(
                raisonSociale, type, nomAdmin, emailAdmin, "+237600000000",
                ModeIntegration.api, null, null, null);
        PartenaireCreeDto cree = partenaireService.creer(appelantSeed, requete);
        UUID partenaireId = cree.partenaire().id();

        if (statutSouhaite == StatutPartenaire.suspendu) {
            partenaireService.suspendre(appelantSeed, partenaireId);
        }

        UtilisateurPartenaire utilisateur = new UtilisateurPartenaire();
        utilisateur.setPartenaire(partenaireRepository.getReferenceById(partenaireId));
        utilisateur.setNom(nomAdmin);
        utilisateur.setEmail(emailAdmin);
        utilisateur.setRole(RoleUtilisateurPartenaire.partenaire_admin);
        utilisateur.setActif(true);
        utilisateur.setMotDePasseHash(passwordEncoder.encode(MOT_DE_PASSE_DEMO));
        utilisateurPartenaireRepository.save(utilisateur);
    }
}
