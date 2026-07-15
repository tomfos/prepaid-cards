package com.afriland.cartes.partenaire;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartenaireExterneRepository extends JpaRepository<PartenaireExterne, UUID> {
}
