package com.afriland.cartes.acteur;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActeurRepository extends JpaRepository<Acteur, UUID> {
}
