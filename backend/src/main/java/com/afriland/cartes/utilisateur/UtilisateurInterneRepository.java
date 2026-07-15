package com.afriland.cartes.utilisateur;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UtilisateurInterneRepository
        extends JpaRepository<UtilisateurInterne, UUID>, JpaSpecificationExecutor<UtilisateurInterne> {

    /** Le champ de connexion accepte indifferemment l'identifiant AD ou l'email (comme le mock frontend). */
    Optional<UtilisateurInterne> findByIdentifiantAdIgnoreCaseOrEmailIgnoreCase(String identifiantAd, String email);

    /** EF-DOC-07 : liste des administrateurs a notifier en cas d'echec de rapatriement. */
    List<UtilisateurInterne> findByRole(RoleUtilisateur role);
}
