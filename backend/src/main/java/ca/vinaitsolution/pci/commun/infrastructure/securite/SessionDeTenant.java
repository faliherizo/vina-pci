package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import java.util.function.Supplier;

/**
 * Règle d'accès des routes ouvertes à toute session d'un tenant, sans permission propre (délai d'inactivité, avis, bandeau d'arrêt) :
 * une session de la console de l'éditeur n'a pas de tenant et reçoit 403.
 */
public final class SessionDeTenant {

    private SessionDeTenant() {
    }

    public static AuthorizationDecision decider(Supplier<? extends Authentication> authentification, RequestAuthorizationContext contexte) {
        boolean estTenant = authentification.get() instanceof JwtAuthenticationToken jeton
                && jeton.getToken().hasClaim(RevendicationsJeton.LOCATAIRE);
        return new AuthorizationDecision(estTenant);
    }
}
