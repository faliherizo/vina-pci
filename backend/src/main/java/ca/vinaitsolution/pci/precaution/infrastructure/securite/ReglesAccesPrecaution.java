package ca.vinaitsolution.pci.precaution.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PermissionPrecaution;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Matrice route × permission du module precaution (ST-04) ; la portée par installation est appliquée par les cas d'utilisation. */
@Component
public class ReglesAccesPrecaution implements ReglesAcces {

    public static final String LIRE = PermissionPrecaution.LIRE.code();
    public static final String GERER = PermissionPrecaution.GERER.code();
    public static final String ADMINISTRER = PermissionPrecaution.ADMINISTRER.code();
    static final String PARAMETRES = "/api/v1/precaution/parametres";
    static final String PRECAUTIONS = "/api/v1/patients/*/precautions";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, GERER, ADMINISTRER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, PARAMETRES, PRECAUTIONS).hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, PRECAUTIONS, PRECAUTIONS + "/*/levee").hasAuthority(GERER)
                .requestMatchers(HttpMethod.POST, PARAMETRES).hasAuthority(ADMINISTRER);
    }
}
