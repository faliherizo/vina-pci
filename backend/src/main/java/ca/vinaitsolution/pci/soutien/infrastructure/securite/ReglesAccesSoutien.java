package ca.vinaitsolution.pci.soutien.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.commun.infrastructure.securite.SessionDeTenant;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/**
 * Billetterie de soutien (ST-68, ADR 0060). Toute session de tenant signale un problème et suit ses propres billets, sans
 * permission particulière ; le soutien de l'éditeur lit et traite la file avec les permissions {@code plateforme.soutien.*}.
 */
@Component
public class ReglesAccesSoutien implements ReglesAcces {

    public static final String LIRE = "plateforme.soutien.lire";
    public static final String TRAITER = "plateforme.soutien.traiter";
    static final String BILLETS = "/api/v1/soutien/billets";
    static final String FILE = "/api/v1/plateforme/billets";

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, BILLETS, BILLETS + "/*", BILLETS + "/*/capture")
                .access(SessionDeTenant::decider)
                .requestMatchers(HttpMethod.POST, BILLETS, BILLETS + "/*/messages").access(SessionDeTenant::decider)
                .requestMatchers(HttpMethod.GET, FILE, FILE + "/synthese", FILE + "/*", FILE + "/*/capture").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, FILE + "/*/messages", FILE + "/*/priorite", FILE + "/*/statut")
                .hasAuthority(TRAITER);
    }
}
