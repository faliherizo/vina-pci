package ca.vinaitsolution.pci.surveillance.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PermissionSurveillance;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Matrice route × permission du module surveillance (ST-02, ST-03) : approbation, déclaration et décision sont des permissions distinctes. */
@Component
public class ReglesAccesSurveillance implements ReglesAcces {

    public static final String LIRE = PermissionSurveillance.LIRE.code();
    public static final String ADMINISTRER = PermissionSurveillance.ADMINISTRER.code();
    public static final String APPROUVER = PermissionSurveillance.APPROUVER.code();
    public static final String DECLARER = PermissionSurveillance.DECLARER.code();
    public static final String VALIDER = PermissionSurveillance.VALIDER.code();
    static final String RACINE = "/api/v1/surveillance";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, ADMINISTRER, APPROUVER, DECLARER, VALIDER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, RACINE + "/definitions", RACINE + "/jeu-reference", RACINE + "/definitions/*/versions/*/simulation",
                        RACINE + "/parametres", RACINE + "/parametres/acquisition", RACINE + "/cas", RACINE + "/cas/*").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, RACINE + "/definitions", RACINE + "/definitions/*/versions",
                        RACINE + "/parametres", RACINE + "/parametres/workflow/catalogues", RACINE + "/parametres/workflow/regles",
                        RACINE + "/parametres/acquisition", RACINE + "/jeu-reference/import")
                .hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, RACINE + "/definitions/*/publication").hasAuthority(APPROUVER)
                .requestMatchers(HttpMethod.POST, RACINE + "/cas", RACINE + "/cas/*/correction").hasAuthority(DECLARER)
                .requestMatchers(HttpMethod.POST, RACINE + "/cas/*/decisions").hasAuthority(VALIDER);
    }
}
