package ca.vinaitsolution.pci.notification.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.notification.domaine.valeur.PermissionNotification;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.function.Supplier;

/** Matrice route × permission des notifications (MT-08 a) : désigner les destinataires, consulter la boîte d'envoi. */
@Component
public class ReglesAccesNotification implements ReglesAcces {

    public static final String ADMINISTRER = PermissionNotification.ADMINISTRER.code();
    static final String AVIS = "/api/v1/notifications/avis";

    @Override
    public Set<String> permissions() {
        return Set.of(ADMINISTRER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, "/api/v1/notifications", "/api/v1/notifications/destinataires",
                        "/api/v1/notifications/parametres").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, "/api/v1/notifications/destinataires", "/api/v1/notifications/parametres")
                .hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.GET, AVIS, AVIS + "/non-lus").access(ReglesAccesNotification::sessionDeTenant)
                .requestMatchers(HttpMethod.POST, AVIS + "/lecture", AVIS + "/*/lecture").access(ReglesAccesNotification::sessionDeTenant);
    }

    /**
     * Avis dans l'application (ST-32, R-6) : toute session de tenant les lit, chacun ne voyant que les types de ses permissions ;
     * la console de l'éditeur n'a pas de tenant (403).
     */
    static AuthorizationDecision sessionDeTenant(Supplier<? extends Authentication> authentification, RequestAuthorizationContext contexte) {
        boolean estTenant = authentification.get() instanceof JwtAuthenticationToken jeton
                && jeton.getToken().hasClaim(RevendicationsJeton.LOCATAIRE);
        return new AuthorizationDecision(estTenant);
    }
}
