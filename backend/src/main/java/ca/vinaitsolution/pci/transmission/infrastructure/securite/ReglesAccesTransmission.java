package ca.vinaitsolution.pci.transmission.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PermissionTransmission;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Matrice route × permission des transmissions (ST-07 a) : désignation du déclencheur, file des transmissions ; la file se lit aussi
 * pour saisir à la main une déclaration dans SI-SPIN (ST-76).
 */
@Component
public class ReglesAccesTransmission implements ReglesAcces {

    public static final String ADMINISTRER = PermissionTransmission.ADMINISTRER.code();
    public static final String SAISIR = PermissionTransmission.SAISIR.code();
    static final String RACINE = "/api/v1/transmissions";

    @Override
    public Set<String> permissions() {
        return Set.of(ADMINISTRER, SAISIR);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, RACINE).hasAnyAuthority(ADMINISTRER, SAISIR)
                .requestMatchers(HttpMethod.GET, RACINE + "/designation").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, RACINE + "/designation").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, RACINE + "/*/saisie").hasAuthority(SAISIR);
    }
}
