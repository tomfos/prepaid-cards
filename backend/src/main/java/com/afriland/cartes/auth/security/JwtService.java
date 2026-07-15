package com.afriland.cartes.auth.security;

import com.afriland.cartes.auth.Permission;
import com.afriland.cartes.auth.dto.SessionDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Emission et validation des JWT de session. Le token porte les memes
 * informations que {@link SessionDto} (profil, role, partenaire, permissions)
 * pour que la validation d'une requete API n'ait pas besoin de retourner en
 * base a chaque appel (services sans etat, cf. ENF-SCA-03 du CDC).
 */
@Component
public class JwtService {

    private static final String CLAIM_PROFIL = "profil";
    private static final String CLAIM_NOM_AFFICHE = "nomAffiche";
    private static final String CLAIM_EMAIL_OU_IDENTIFIANT = "emailOuIdentifiant";
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_PARTENAIRE_ID = "partenaireId";
    private static final String CLAIM_PARTENAIRE_NOM = "partenaireNom";
    private static final String CLAIM_PERMISSIONS = "permissions";

    private final SecretKey cle;
    private final long dureeValiditeMinutes;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-minutes}") long dureeValiditeMinutes) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.dureeValiditeMinutes = dureeValiditeMinutes;
    }

    public String genererToken(SessionDto session) {
        Instant maintenant = Instant.now();
        Instant expiration = maintenant.plus(Duration.ofMinutes(dureeValiditeMinutes));

        var builder = Jwts.builder()
                .subject(session.acteurId().toString())
                .claim(CLAIM_PROFIL, session.profil().name())
                .claim(CLAIM_NOM_AFFICHE, session.nomAffiche())
                .claim(CLAIM_EMAIL_OU_IDENTIFIANT, session.emailOuIdentifiant())
                .claim(CLAIM_PERMISSIONS, session.permissions().stream().map(Permission::getCode).toList())
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(expiration));

        if (session.role() != null) {
            builder.claim(CLAIM_ROLE, session.role().name());
        }
        if (session.partenaireId() != null) {
            builder.claim(CLAIM_PARTENAIRE_ID, session.partenaireId().toString());
            builder.claim(CLAIM_PARTENAIRE_NOM, session.partenaireNom());
        }

        return builder.signWith(cle, Jwts.SIG.HS256).compact();
    }

    /** @throws io.jsonwebtoken.JwtException si le token est invalide, expire ou mal signe. */
    public Claims analyser(String token) {
        Jws<Claims> jws = Jwts.parser().verifyWith(cle).build().parseSignedClaims(token);
        return jws.getPayload();
    }

    @SuppressWarnings("unchecked")
    public List<String> extrairePermissions(Claims claims) {
        return (List<String>) claims.get(CLAIM_PERMISSIONS, List.class);
    }

    public String claimProfil(Claims claims) {
        return claims.get(CLAIM_PROFIL, String.class);
    }

    public String claimNomAffiche(Claims claims) {
        return claims.get(CLAIM_NOM_AFFICHE, String.class);
    }

    public String claimEmailOuIdentifiant(Claims claims) {
        return claims.get(CLAIM_EMAIL_OU_IDENTIFIANT, String.class);
    }

    public String claimRole(Claims claims) {
        return claims.get(CLAIM_ROLE, String.class);
    }

    public String claimPartenaireId(Claims claims) {
        return claims.get(CLAIM_PARTENAIRE_ID, String.class);
    }

    public String claimPartenaireNom(Claims claims) {
        return claims.get(CLAIM_PARTENAIRE_NOM, String.class);
    }
}
