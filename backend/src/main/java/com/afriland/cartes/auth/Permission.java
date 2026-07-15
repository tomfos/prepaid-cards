package com.afriland.cartes.auth;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Miroir exact de l'union de types {@code Permission} du frontend
 * (core/models/auth.model.ts). La forme JSON exposee reste le code a points
 * ("kyc.consulter_tout"...) meme si le nom de constante Java remplace le
 * point par un underscore (contrainte du langage).
 */
public enum Permission {
    kyc_consulter_tout("kyc.consulter_tout"),
    kyc_consulter_partenaire("kyc.consulter_partenaire"),
    kyc_rejeter("kyc.rejeter"),
    partenaire_gerer("partenaire.gerer"),
    partenaire_consulter_activite("partenaire.consulter_activite"),
    token_gerer("token.gerer"),
    transaction_consulter_tout("transaction.consulter_tout"),
    transaction_consulter_partenaire("transaction.consulter_partenaire"),
    utilisateur_gerer("utilisateur.gerer"),
    notification_gerer("notification.gerer"),
    parametre_gerer("parametre.gerer"),
    audit_consulter("audit.consulter"),
    export_executer("export.executer"),
    commande_passer("commande.passer"),

    // Absentes du catalogue frontend (core/models/auth.model.ts) alors que le
    // CDC §8 definit un role "Agent activateur" dont l'activation de carte est
    // l'unique raison d'etre (EF-CRT-01) - meme categorie de lacune que
    // utilisateur_partenaire ou les colonnes d'apercu credential_api : ajout
    // minimal et documente plutot que de gater sur un role en dur.
    carte_activer("carte.activer"),
    carte_bloquer("carte.bloquer");

    private final String code;

    Permission(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    private static final Map<String, Permission> PAR_CODE =
            Arrays.stream(values()).collect(Collectors.toMap(Permission::getCode, Function.identity()));

    @JsonCreator
    public static Permission depuisCode(String code) {
        Permission permission = PAR_CODE.get(code);
        if (permission == null) {
            throw new IllegalArgumentException("Code de permission inconnu : " + code);
        }
        return permission;
    }
}
