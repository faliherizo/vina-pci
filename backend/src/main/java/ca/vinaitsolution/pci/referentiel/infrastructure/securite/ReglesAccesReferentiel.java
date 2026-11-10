package ca.vinaitsolution.pci.referentiel.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/** Matrice route × permission du module referentiel (ADR 0007). */
@Component
public class ReglesAccesReferentiel implements ReglesAcces {

    public static final String LIRE = "referentiel.lire";
    public static final String ADMINISTRER = "referentiel.administrer";
    static final String TYPES = "/api/v1/referentiels/types-identifiant";

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, TYPES).hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, TYPES).hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, TYPES + "/*/activation", TYPES + "/*/desactivation")
                .hasAuthority(ADMINISTRER);
    }
}
