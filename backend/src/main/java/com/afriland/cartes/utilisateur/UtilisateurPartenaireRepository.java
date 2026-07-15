package com.afriland.cartes.utilisateur;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurPartenaireRepository extends JpaRepository<UtilisateurPartenaire, UUID> {

    Optional<UtilisateurPartenaire> findByEmailIgnoreCase(String email);

    Page<UtilisateurPartenaire> findByPartenaire_Id(UUID partenaireId, Pageable pageable);
}
