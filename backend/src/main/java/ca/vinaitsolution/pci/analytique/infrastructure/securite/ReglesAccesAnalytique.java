package ca.vinaitsolution.pci.analytique.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PermissionAnalytique;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Matrice route × permission du module analytique (ST-08) : consulter et exporter (lire), administrer les indicateurs ;
 * l'export nominatif est décidé par le gestionnaire selon {@code analytique.exporter-nominatif} (sinon dé-identifié, CA-2).
 */
@Component
public class ReglesAccesAnalytique implements ReglesAcces {

    public static final String LIRE = PermissionAnalytique.LIRE.code();
    public static final String ADMINISTRER = PermissionAnalytique.ADMINISTRER.code();
    public static final String EXPORTER_NOMINATIF = PermissionAnalytique.EXPORTER_NOMINATIF.code();
    static final String RACINE = "/api/v1/analytique";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, ADMINISTRER, EXPORTER_NOMINATIF);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, RACINE + "/indicateurs", RACINE + "/indicateurs/*/resultat",
                        RACINE + "/indicateurs/*/resultat/export", RACINE + "/courbe", RACINE + "/parametres").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, RACINE + "/exports/cas").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, RACINE + "/indicateurs", RACINE + "/indicateurs/*/revision").hasAuthority(ADMINISTRER);
    }
}
