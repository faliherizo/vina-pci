package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;
import java.util.UUID;

/** Un jeton sans tenant valide est rejeté à la validation : aucun tenant par défaut, aucun repli (MT-CA-4). */
public class ValidateurLocataire implements OAuth2TokenValidator<Jwt> {

    static final String LOCATAIRE_ABSENT = "commun.locataire.absent";

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jeton) {
        return Optional.ofNullable(jeton.getClaimAsString(RevendicationsJeton.LOCATAIRE))
                .filter(ValidateurLocataire::estUuid)
                .map(locataire -> OAuth2TokenValidatorResult.success())
                .orElseGet(() -> OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, LOCATAIRE_ABSENT, null)));
    }

    private static boolean estUuid(String valeur) {
        try {
            return UUID.fromString(valeur).toString().equalsIgnoreCase(valeur);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
