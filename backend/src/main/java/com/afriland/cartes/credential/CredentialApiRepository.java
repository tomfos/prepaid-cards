package com.afriland.cartes.credential;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CredentialApiRepository extends JpaRepository<CredentialApi, UUID> {

    Optional<CredentialApi> findByAppId(String appId);

    Page<CredentialApi> findByPartenaireExterne_Id(UUID partenaireId, Pageable pageable);

    List<CredentialApi> findByPartenaireExterne_IdAndStatutNot(UUID partenaireId, StatutCredential statut);
}
