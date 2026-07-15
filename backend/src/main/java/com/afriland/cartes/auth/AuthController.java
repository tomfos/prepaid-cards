package com.afriland.cartes.auth;

import com.afriland.cartes.auth.dto.LoginEmployeRequest;
import com.afriland.cartes.auth.dto.LoginPartenaireRequest;
import com.afriland.cartes.auth.dto.LoginResponse;
import com.afriland.cartes.auth.dto.SessionDto;
import com.afriland.cartes.auth.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Connexion employes (Active Directory) et partenaires, session courante")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login/employe")
    @Operation(summary = "Connexion d'un employe Afriland (identifiant AD ou email + mot de passe)")
    public LoginResponse loginEmploye(@Valid @RequestBody LoginEmployeRequest requete) {
        return authService.loginEmploye(requete.identifiantAd(), requete.motDePasse());
    }

    @PostMapping("/login/partenaire")
    @Operation(summary = "Connexion d'un utilisateur de l'espace partenaire (email + mot de passe)")
    public LoginResponse loginPartenaire(@Valid @RequestBody LoginPartenaireRequest requete) {
        return authService.loginPartenaire(requete.email(), requete.motDePasse());
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Session courante decodee depuis le token JWT")
    public SessionDto me(@AuthenticationPrincipal AuthenticatedUser utilisateur) {
        return utilisateur.toSessionDto();
    }
}
