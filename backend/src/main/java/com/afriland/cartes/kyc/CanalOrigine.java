package com.afriland.cartes.kyc;

/**
 * Miroir de {@code CanalOrigine} du frontend (kyc.model.ts). Stockee en TEXT
 * libre cote base (pas un enum Postgres natif) - {@code @Enumerated(STRING)}
 * suffit, sans {@code @JdbcTypeCode(NAMED_ENUM)}.
 */
public enum CanalOrigine {
    banque,
    agence,
    EMF,
    FinTech
}
