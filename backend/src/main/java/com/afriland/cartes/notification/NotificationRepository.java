package com.afriland.cartes.notification;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, UUID>, JpaSpecificationExecutor<Notification> {

    @Query("SELECT n.canal, COUNT(n) FROM Notification n WHERE (:destinataireId IS NULL OR n.destinataire.id = :destinataireId) GROUP BY n.canal")
    List<Object[]> compterParCanal(@Param("destinataireId") UUID destinataireId);

    long countByDestinataire_Id(UUID destinataireId);

    long countByStatutEnvoiAndDestinataire_Id(StatutEnvoiNotification statut, UUID destinataireId);

    long countByStatutEnvoi(StatutEnvoiNotification statut);
}
