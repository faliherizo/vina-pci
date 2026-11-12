package ca.vinaitsolution.pci.eclosion.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.PermissionEclosion;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Matrice route × permission du module eclosion (ST-06) : consulter, gérer, paramétrer. */
@Component
public class ReglesAccesEclosion implements ReglesAcces {

    public static final String LIRE = PermissionEclosion.LIRE.code();
    public static final String GERER = PermissionEclosion.GERER.code();
    public static final String ADMINISTRER = PermissionEclosion.ADMINISTRER.code();
    static final String ECLOSIONS = "/api/v1/eclosions";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, GERER, ADMINISTRER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, ECLOSIONS, ECLOSIONS + "/*").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, ECLOSIONS + "/parametres/catalogues", ECLOSIONS + "/parametres/signaux")
                .hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, ECLOSIONS, ECLOSIONS + "/*/perimetre", ECLOSIONS + "/*/cas", ECLOSIONS + "/*/cloture")
                .hasAuthority(GERER);
    }
}
