package com.afriland.cartes.auth.security;

import com.afriland.cartes.auth.Permission;
import com.afriland.cartes.auth.ProfilConnexion;
import com.afriland.cartes.utilisateur.RoleUtilisateur;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Valide le JWT porte par l'en-tete Authorization (EF-GTW-02 : chaque appel
 * API doit etre authentifie). En cas de token absent, invalide ou expire, ne
 * leve pas d'exception ici : le contexte de securite reste vide et c'est la
 * regle d'autorisation de {@code SecurityConfig} qui rejette (401) les routes
 * protegees.
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIXE_BEARER = "Bearer ";

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String enTete = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (enTete != null && enTete.startsWith(PREFIXE_BEARER)) {
            String token = enTete.substring(PREFIXE_BEARER.length());
            try {
                authentifierDepuisToken(token);
            } catch (JwtException | IllegalArgumentException e) {
                log.debug("Token JWT rejete : {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }

    private void authentifierDepuisToken(String token) {
        Claims claims = jwtService.analyser(token);

        List<Permission> permissions = jwtService.extrairePermissions(claims).stream()
                .map(Permission::depuisCode)
                .toList();

        String roleBrut = jwtService.claimRole(claims);
        String partenaireIdBrut = jwtService.claimPartenaireId(claims);

        AuthenticatedUser utilisateur = new AuthenticatedUser(
                UUID.fromString(claims.getSubject()),
                ProfilConnexion.valueOf(jwtService.claimProfil(claims)),
                jwtService.claimNomAffiche(claims),
                jwtService.claimEmailOuIdentifiant(claims),
                roleBrut != null ? RoleUtilisateur.valueOf(roleBrut) : null,
                partenaireIdBrut != null ? UUID.fromString(partenaireIdBrut) : null,
                jwtService.claimPartenaireNom(claims),
                permissions,
                claims.getIssuedAt().toInstant());

        List<SimpleGrantedAuthority> autorites = permissions.stream()
                .map(p -> new SimpleGrantedAuthority("PERM_" + p.getCode()))
                .toList();

        var authentication = new UsernamePasswordAuthenticationToken(utilisateur, null, autorites);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
