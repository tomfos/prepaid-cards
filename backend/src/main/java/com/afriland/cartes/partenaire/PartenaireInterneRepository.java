package com.afriland.cartes.partenaire;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartenaireInterneRepository extends JpaRepository<PartenaireInterne, UUID> {
}
