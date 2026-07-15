package com.afriland.cartes.notification;

import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class NotificationSpecifications {

    private NotificationSpecifications() {
    }

    public static Specification<Notification> destinataireEgal(UUID destinataireId) {
        return (root, query, cb) -> destinataireId == null ? null : cb.equal(root.get("destinataire").get("id"), destinataireId);
    }

    public static Specification<Notification> canalEgal(CanalNotification canal) {
        return (root, query, cb) -> canal == null ? null : cb.equal(root.get("canal"), canal);
    }

    public static Specification<Notification> evenementEgal(EvenementNotification evenement) {
        return (root, query, cb) -> evenement == null ? null : cb.equal(root.get("evenement"), evenement);
    }

    public static Specification<Notification> statutEnvoiEgal(StatutEnvoiNotification statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statutEnvoi"), statut);
    }
}
