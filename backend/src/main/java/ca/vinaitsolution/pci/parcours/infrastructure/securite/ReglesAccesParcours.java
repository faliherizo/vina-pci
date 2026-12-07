package ca.vinaitsolution.pci.parcours.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PermissionParcours;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Matrice route × permission du module parcours (ST-01, ST-04, ST-51). */
@Component
public class ReglesAccesParcours implements ReglesAcces {

    public static final String LIRE = PermissionParcours.LIRE.code();

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, "/api/v1/patients/*/sejours", "/api/v1/parcours/sejours",
                "/api/v1/parcours/readmissions", "/api/v1/parcours/rendez-vous-attendus").hasAuthority(LIRE);
    }
}
