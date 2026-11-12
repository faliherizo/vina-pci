package ca.vinaitsolution.pci.retention.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.retention.domaine.valeur.PermissionRetention;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Matrice route × permission de la rétention (MT-08 b) : fixer les durées, consulter le registre des purges. */
@Component
public class ReglesAccesRetention implements ReglesAcces {

    public static final String ADMINISTRER = PermissionRetention.ADMINISTRER.code();

    @Override
    public Set<String> permissions() {
        return Set.of(ADMINISTRER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, "/api/v1/retention/politique", "/api/v1/retention/purges").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, "/api/v1/retention/politique").hasAuthority(ADMINISTRER);
    }
}
