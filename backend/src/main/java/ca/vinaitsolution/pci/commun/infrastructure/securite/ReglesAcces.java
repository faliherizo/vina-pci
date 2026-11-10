package ca.vinaitsolution.pci.commun.infrastructure.securite;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * Contribution d'un module à la matrice route × permission (ADR 0007). Chaque module déclare ses routes ; toute route non
 * déclarée est refusée par la configuration commune (refus par défaut).
 */
public interface ReglesAcces {

    void appliquer(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations);
}
