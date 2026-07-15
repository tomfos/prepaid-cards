package com.afriland.cartes.partenaire;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface PartenaireRepository extends JpaRepository<Partenaire, UUID>, JpaSpecificationExecutor<Partenaire> {

    /** Genere atomiquement (cote base) le prochain numero du code de cloisonnement PART-000001... */
    @Query(value = "SELECT nextval('partenaire_code_seq')", nativeQuery = true)
    Long prochaineValeurSequenceCode();
}
