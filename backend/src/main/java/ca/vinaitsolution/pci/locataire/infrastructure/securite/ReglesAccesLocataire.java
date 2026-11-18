package ca.vinaitsolution.pci.locataire.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/** Console plateforme (ADR 0011) : permissions {@code plateforme.*}, accordées aux seuls jetons de portée plateforme. */
@Component
public class ReglesAccesLocataire implements ReglesAcces {

    public static final String LIRE = "plateforme.locataires.lire";
    public static final String ADMINISTRER = "plateforme.locataires.administrer";
    public static final String DETRUIRE = "plateforme.locataires.detruire";
    static final String LOCATAIRES = "/api/v1/plateforme/locataires";

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, LOCATAIRES, LOCATAIRES + "/*").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, LOCATAIRES, LOCATAIRES + "/*/suspension", LOCATAIRES + "/*/reactivation")
                .hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.GET, LOCATAIRES + "/*/destruction", LOCATAIRES + "/*/modules").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, LOCATAIRES + "/*/modules").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, LOCATAIRES + "/*/destruction", LOCATAIRES + "/*/destruction/approbation")
                .hasAuthority(DETRUIRE);
    }
}
