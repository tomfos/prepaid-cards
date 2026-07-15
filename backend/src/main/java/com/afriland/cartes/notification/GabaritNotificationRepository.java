package com.afriland.cartes.notification;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GabaritNotificationRepository extends JpaRepository<GabaritNotification, UUID> {

    Optional<GabaritNotification> findByEvenementAndCanalAndActifTrue(EvenementNotification evenement, CanalNotification canal);
}
