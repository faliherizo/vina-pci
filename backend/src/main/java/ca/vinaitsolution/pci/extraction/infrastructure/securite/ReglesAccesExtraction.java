package ca.vinaitsolution.pci.extraction.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.extraction.domaine.valeur.PermissionExtraction;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Matrice route × permission du module extraction (ST-45) : émettre, lister et révoquer ses propres clés. Les flux lus avec une clé
 * relèvent du module analytique ({@code /api/v1/analytique/flux/**}).
 */
@Component
public class ReglesAccesExtraction implements ReglesAcces {

    public static final String UTILISER = PermissionExtraction.UTILISER.code();
    static final String CLES = "/api/v1/extraction/cles";

    @Override
    public Set<String> permissions() {
        return Set.of(UTILISER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, CLES).hasAuthority(UTILISER)
                .requestMatchers(HttpMethod.POST, CLES, CLES + "/*/revocation").hasAuthority(UTILISER);
    }
}
