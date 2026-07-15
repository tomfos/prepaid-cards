package com.afriland.cartes.carte;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CommandeCartesRepository extends JpaRepository<CommandeCartes, UUID>, JpaSpecificationExecutor<CommandeCartes> {
}
