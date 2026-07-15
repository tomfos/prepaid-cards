package com.afriland.cartes.auth;

import com.afriland.cartes.utilisateur.RoleUtilisateur;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Miroir exact de PERMISSIONS_PAR_ROLE_INTERNE / PERMISSIONS_PARTENAIRE_ADMIN /
 * PERMISSIONS_PARTENAIRE_OPERATEUR (frontend core/models/auth.model.ts).
 * Source unique de verite cote backend pour deriver les permissions a la
 * connexion - la moindre divergence avec le frontend doit etre corrigee ici.
 */
public final class PermissionCatalog {

    private PermissionCatalog() {
    }

    private static final Map<RoleUtilisateur, List<Permission>> PAR_ROLE_INTERNE = new EnumMap<>(RoleUtilisateur.class);

    static {
        PAR_ROLE_INTERNE.put(RoleUtilisateur.admin, List.of(
                Permission.kyc_consulter_tout,
                Permission.kyc_rejeter,
                Permission.partenaire_gerer,
                Permission.partenaire_consulter_activite,
                Permission.token_gerer,
                Permission.transaction_consulter_tout,
                Permission.utilisateur_gerer,
                Permission.notification_gerer,
                Permission.parametre_gerer,
                Permission.audit_consulter,
                Permission.export_executer,
                Permission.carte_activer,
                Permission.carte_bloquer));

        PAR_ROLE_INTERNE.put(RoleUtilisateur.gestionnaire, List.of(
                Permission.kyc_consulter_tout,
                Permission.kyc_rejeter,
                Permission.partenaire_consulter_activite,
                Permission.transaction_consulter_tout,
                Permission.export_executer,
                Permission.notification_gerer,
                Permission.carte_bloquer));

        PAR_ROLE_INTERNE.put(RoleUtilisateur.agent, List.of(
                Permission.kyc_consulter_tout,
                Permission.carte_activer));

        PAR_ROLE_INTERNE.put(RoleUtilisateur.comptable, List.of(
                Permission.transaction_consulter_tout,
                Permission.export_executer));

        PAR_ROLE_INTERNE.put(RoleUtilisateur.lecture_seule, List.of(
                Permission.kyc_consulter_tout,
                Permission.transaction_consulter_tout,
                Permission.audit_consulter,
                Permission.export_executer));
    }

    public static final List<Permission> PARTENAIRE_ADMIN = List.of(
            Permission.kyc_consulter_partenaire,
            Permission.transaction_consulter_partenaire,
            Permission.commande_passer,
            Permission.utilisateur_gerer,
            Permission.token_gerer,
            Permission.export_executer);

    public static final List<Permission> PARTENAIRE_OPERATEUR = List.of(
            Permission.kyc_consulter_partenaire,
            Permission.transaction_consulter_partenaire);

    public static List<Permission> pourRoleInterne(RoleUtilisateur role) {
        return PAR_ROLE_INTERNE.getOrDefault(role, List.of());
    }
}
