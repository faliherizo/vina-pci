package ca.vinaitsolution.pci.identite.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.commun.infrastructure.securite.SessionDeTenant;
import ca.vinaitsolution.pci.identite.application.requete.gestionnaire.ResoudrePermissionsGestionnaire;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Matrice route × permission du module identite (MT-07). */
@Component
public class ReglesAccesIdentite implements ReglesAcces {

    public static final String LIRE = ResoudrePermissionsGestionnaire.LIRE;
    public static final String ADMINISTRER = ResoudrePermissionsGestionnaire.ADMINISTRER;
    static final String CONNEXION = "/api/v1/connexion";
    static final String ACCES = "/api/v1/acces";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, ADMINISTRER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, ACCES + "/roles", ACCES + "/permissions", ACCES + "/utilisateurs",
                        ACCES + "/utilisateurs/*/attributions", ACCES + "/utilisateurs/*/identites").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.GET, CONNEXION + "/compte").authenticated()
                .requestMatchers(HttpMethod.GET, CONNEXION + "/session").access(SessionDeTenant::decider)
                .requestMatchers(HttpMethod.GET, ACCES + "/session").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, ACCES + "/session").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, CONNEXION + "/invitation").authenticated()
                .requestMatchers(HttpMethod.POST, ACCES + "/roles", ACCES + "/utilisateurs",
                        ACCES + "/utilisateurs/*/desactivation", ACCES + "/utilisateurs/*/reactivation",
                        ACCES + "/utilisateurs/*/attributions", ACCES + "/utilisateurs/*/attributions/*/retrait",
                        ACCES + "/utilisateurs/*/identites", ACCES + "/utilisateurs/*/identites/*/retrait",
                        ACCES + "/utilisateurs/*/invitation", ACCES + "/roles/*/retrait")
                .hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.PUT, ACCES + "/roles/*").hasAuthority(ADMINISTRER);
    }
}
