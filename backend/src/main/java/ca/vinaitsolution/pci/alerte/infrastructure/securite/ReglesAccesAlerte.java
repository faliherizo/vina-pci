package ca.vinaitsolution.pci.alerte.infrastructure.securite;

import ca.vinaitsolution.pci.alerte.domaine.valeur.PermissionAlerte;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Matrice route × permission du module alerte (ST-05) : lire la file, accuser, gérer les portages, désigner les catalogues. */
@Component
public class ReglesAccesAlerte implements ReglesAcces {

    public static final String LIRE = PermissionAlerte.LIRE.code();
    public static final String ACCUSER = PermissionAlerte.ACCUSER.code();
    public static final String GERER = PermissionAlerte.GERER.code();
    public static final String ADMINISTRER = PermissionAlerte.ADMINISTRER.code();
    static final String ALERTES = "/api/v1/alertes";
    static final String PARAMETRES = "/api/v1/alertes/parametres";
    static final String PORTAGES = "/api/v1/patients/*/portages";
    static final String CONTACTS = "/api/v1/alertes/contacts";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, ACCUSER, GERER, ADMINISTRER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, ALERTES, PARAMETRES, PORTAGES, CONTACTS).hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, CONTACTS + "/suivis").hasAuthority(GERER)
                .requestMatchers(HttpMethod.POST, ALERTES + "/*/accuse").hasAuthority(ACCUSER)
                .requestMatchers(HttpMethod.POST, PORTAGES, PORTAGES + "/*/levee").hasAuthority(GERER)
                .requestMatchers(HttpMethod.POST, PARAMETRES).hasAuthority(ADMINISTRER);
    }
}
