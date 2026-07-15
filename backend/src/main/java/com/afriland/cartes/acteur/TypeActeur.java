package com.afriland.cartes.acteur;

/**
 * Miroir exact des labels du type Postgres {@code type_acteur} (V1__init_schema.sql).
 * Les noms de constantes restent en minuscules pour correspondre litteralement
 * aux labels natifs via {@code @JdbcTypeCode(SqlTypes.NAMED_ENUM)}.
 */
public enum TypeActeur {
    client,
    partenaire,
    utilisateur_interne
}
