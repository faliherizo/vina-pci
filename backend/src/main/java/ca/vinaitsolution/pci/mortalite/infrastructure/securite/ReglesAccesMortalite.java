package ca.vinaitsolution.pci.mortalite.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PermissionMortalite;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Matrice route × permission du module mortalite (ST-22) : consulter le décès et le rapport, déclarer, retirer et compléter (ST-34)
 * un décès.
 */
@Component
public class ReglesAccesMortalite implements ReglesAcces {

    public static final String LIRE = PermissionMortalite.LIRE.code();
    public static final String DECLARER = PermissionMortalite.DECLARER.code();
    static final String DECES_PATIENT = "/api/v1/patients/*/deces";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, DECLARER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, DECES_PATIENT, "/api/v1/mortalite/rapport").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, DECES_PATIENT, DECES_PATIENT + "/*/retrait", DECES_PATIENT + "/*/complement").hasAuthority(DECLARER);
    }
}
