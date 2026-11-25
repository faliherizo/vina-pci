package ca.vinaitsolution.pci.evenement.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PermissionEvenement;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Matrice route × permission des événements de la fiche (MT-06 b) : consulter, saisir, désigner les alertes de complication (ST-23). */
@Component
public class ReglesAccesEvenement implements ReglesAcces {

    public static final String LIRE = PermissionEvenement.LIRE.code();
    public static final String SAISIR = PermissionEvenement.SAISIR.code();
    public static final String ADMINISTRER = PermissionEvenement.ADMINISTRER.code();
    static final String EVENEMENTS_PATIENT = "/api/v1/patients/*/evenements";
    static final String ALERTES = "/api/v1/evenements/alertes";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, SAISIR, ADMINISTRER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, EVENEMENTS_PATIENT, "/api/v1/evenements/formulaires", "/api/v1/evenements/rapport")
                .hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, EVENEMENTS_PATIENT).hasAuthority(SAISIR)
                .requestMatchers(HttpMethod.GET, ALERTES).hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, ALERTES).hasAuthority(ADMINISTRER);
    }
}
