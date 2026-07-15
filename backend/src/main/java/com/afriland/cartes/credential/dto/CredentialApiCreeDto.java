package com.afriland.cartes.credential.dto;

/**
 * Reponse de creation/rotation : secret et token en clair, une seule fois
 * (EF-TOK-02 : "le secret ne doit jamais etre affiche en clair apres sa
 * generation initiale"). Le frontend doit les afficher immediatement puis ne
 * plus jamais les redemander - ils ne sont pas recuperables ensuite.
 */
public record CredentialApiCreeDto(
        CredentialApiDto credential,
        String secretEnClair,
        String tokenEnClair
) {
}
