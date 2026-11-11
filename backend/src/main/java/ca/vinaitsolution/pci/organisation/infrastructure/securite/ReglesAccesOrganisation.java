package ca.vinaitsolution.pci.organisation.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/** Matrice route × permission du module organisation (ADR 0007). */
@Component
public class ReglesAccesOrganisation implements ReglesAcces {

    public static final String LIRE = "organisation.lire";
    public static final String ADMINISTRER = "organisation.administrer";
    static final String INSTALLATIONS = "/api/v1/installations";

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, INSTALLATIONS, INSTALLATIONS + "/types", INSTALLATIONS + "/parametres",
                        INSTALLATIONS + "/*/unites").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, INSTALLATIONS, INSTALLATIONS + "/parametres", INSTALLATIONS + "/*/unites",
                        INSTALLATIONS + "/*/fermeture").hasAuthority(ADMINISTRER);
    }
}
