package ca.vinaitsolution.pci.exposition.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PermissionExposition;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Matrice route × permission du module exposition (ST-03 bis) : consulter, gérer les expositions, paramétrer. */
@Component
public class ReglesAccesExposition implements ReglesAcces {

    public static final String LIRE = PermissionExposition.LIRE.code();
    public static final String GERER = PermissionExposition.GERER.code();
    public static final String ADMINISTRER = PermissionExposition.ADMINISTRER.code();
    static final String EXPOSITIONS_PATIENT = "/api/v1/patients/*/expositions";
    static final String EXPOSITIONS = "/api/v1/expositions";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, GERER, ADMINISTRER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, EXPOSITIONS_PATIENT, EXPOSITIONS + "/denominateurs", EXPOSITIONS + "/parametres")
                .hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, EXPOSITIONS_PATIENT, EXPOSITIONS_PATIENT + "/*/retrait").hasAuthority(GERER)
                .requestMatchers(HttpMethod.POST, EXPOSITIONS + "/parametres/catalogue", EXPOSITIONS + "/parametres/denombrements")
                .hasAuthority(ADMINISTRER);
    }
}
