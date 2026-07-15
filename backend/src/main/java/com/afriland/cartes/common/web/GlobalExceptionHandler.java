package com.afriland.cartes.common.web;

import com.afriland.cartes.auth.exception.CompteInactifException;
import com.afriland.cartes.auth.exception.InvalidCredentialsException;
import com.afriland.cartes.common.exception.RessourceIntrouvableException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiError> gererIdentifiantsInvalides(InvalidCredentialsException ex, HttpServletRequest requete) {
        return construire(HttpStatus.UNAUTHORIZED, ex.getMessage(), requete);
    }

    @ExceptionHandler(CompteInactifException.class)
    public ResponseEntity<ApiError> gererCompteInactif(CompteInactifException ex, HttpServletRequest requete) {
        return construire(HttpStatus.FORBIDDEN, ex.getMessage(), requete);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> gererValidation(MethodArgumentNotValidException ex, HttpServletRequest requete) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
                .collect(Collectors.joining(" ; "));
        return construire(HttpStatus.BAD_REQUEST, message, requete);
    }

    // Note : @PreAuthorize (securite de methode) leve AuthorizationDeniedException pendant
    // l'invocation du controleur - elle est donc interceptee ici par @RestControllerAdvice
    // AVANT de pouvoir atteindre RestAccessDeniedHandler (qui ne voit que les refus survenus
    // plus tot dans la chaine de filtres, ex. authorizeHttpRequests). AccessDeniedException est
    // le type parent commun aux deux : ce handler couvre donc les deux origines de refus.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> gererAccesRefuse(AccessDeniedException ex, HttpServletRequest requete) {
        return construire(HttpStatus.FORBIDDEN, "Vous n'avez pas la permission d'effectuer cette action.", requete);
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ApiError> gererRessourceIntrouvable(RessourceIntrouvableException ex, HttpServletRequest requete) {
        return construire(HttpStatus.NOT_FOUND, ex.getMessage(), requete);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> gererViolationIntegrite(DataIntegrityViolationException ex, HttpServletRequest requete) {
        return construire(HttpStatus.CONFLICT, "Cette operation viole une contrainte d'unicite (valeur deja utilisee).", requete);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> gererEtatIllegal(IllegalStateException ex, HttpServletRequest requete) {
        return construire(HttpStatus.CONFLICT, ex.getMessage(), requete);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> gererArgumentIllegal(IllegalArgumentException ex, HttpServletRequest requete) {
        return construire(HttpStatus.BAD_REQUEST, ex.getMessage(), requete);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> gererMethodeNonSupportee(HttpRequestMethodNotSupportedException ex, HttpServletRequest requete) {
        return construire(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), requete);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiError> gererRouteInconnue(NoHandlerFoundException ex, HttpServletRequest requete) {
        return construire(HttpStatus.NOT_FOUND, "Route inconnue : " + requete.getRequestURI(), requete);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> gererErreurGenerique(Exception ex, HttpServletRequest requete) {
        log.error("Erreur non geree sur {}", requete.getRequestURI(), ex);
        return construire(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur inattendue est survenue.", requete);
    }

    private ResponseEntity<ApiError> construire(HttpStatus statut, String message, HttpServletRequest requete) {
        ApiError erreur = new ApiError(OffsetDateTime.now(), statut.value(), statut.getReasonPhrase(), message, requete.getRequestURI());
        return ResponseEntity.status(statut).body(erreur);
    }
}
