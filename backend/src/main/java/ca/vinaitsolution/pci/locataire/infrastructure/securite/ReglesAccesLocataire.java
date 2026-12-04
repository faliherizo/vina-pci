package ca.vinaitsolution.pci.locataire.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/** Console plateforme (ADR 0011) : permissions {@code plateforme.*}, accordées aux seuls jetons de portée plateforme. */
@Component
public class ReglesAccesLocataire implements ReglesAcces {

    public static final String LIRE = "plateforme.locataires.lire";
    public static final String ADMINISTRER = "plateforme.locataires.administrer";
    public static final String DETRUIRE = "plateforme.locataires.detruire";
    public static final String LIRE_OFFRES = "plateforme.offres.lire";
    public static final String ADMINISTRER_OFFRES = "plateforme.offres.administrer";
    static final String LOCATAIRES = "/api/v1/plateforme/locataires";
    static final String OFFRES = "/api/v1/plateforme/offres";
    static final String MODULES = "/api/v1/plateforme/modules";
    public static final String LIRE_FACTURATION = "plateforme.facturation.lire";
    public static final String ADMINISTRER_FACTURATION = "plateforme.facturation.administrer";
    /** Lecture publique d'une organisation par son code : on s'y connecte (MT-12, règle 7). */
    static final String ORGANISATIONS = "/api/v1/connexion/organisations";
    static final String TAXES = "/api/v1/plateforme/taxes";
    static final String PREFACTURES = "/api/v1/plateforme/prefactures";
    public static final String LIRE_ARRETS = "plateforme.arrets.lire";
    public static final String ADMINISTRER_ARRETS = "plateforme.arrets.administrer";
    static final String ARRETS = "/api/v1/plateforme/arrets";
    /** Bandeau d'arrêt planifié (ST-41) : toute session de tenant le lit, sans permission particulière. */
    static final String ARRETS_PLANIFIES = "/api/v1/arrets-planifies";

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, LOCATAIRES, LOCATAIRES + "/*").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, LOCATAIRES, LOCATAIRES + "/*/suspension", LOCATAIRES + "/*/reactivation")
                .hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.GET, LOCATAIRES + "/*/destruction", LOCATAIRES + "/*/modules").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, LOCATAIRES + "/*/modules").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.GET, LOCATAIRES + "/*/abonnement").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, LOCATAIRES + "/*/abonnement").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.GET, LOCATAIRES + "/*/fournisseur-identite").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, LOCATAIRES + "/*/fournisseur-identite").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.GET, ORGANISATIONS, ORGANISATIONS + "/*").permitAll()
                .requestMatchers(HttpMethod.GET, OFFRES, MODULES).hasAuthority(LIRE_OFFRES)
                .requestMatchers(HttpMethod.POST, OFFRES).hasAuthority(ADMINISTRER_OFFRES)
                .requestMatchers(HttpMethod.POST, OFFRES + "/*").hasAuthority(ADMINISTRER_OFFRES)
                .requestMatchers(HttpMethod.POST, OFFRES + "/*/tarif", TAXES, TAXES + "/*", PREFACTURES + "/calcul",
                        PREFACTURES + "/*/validation").hasAuthority(ADMINISTRER_FACTURATION)
                .requestMatchers(HttpMethod.GET, TAXES, PREFACTURES, PREFACTURES + "/export").hasAuthority(LIRE_FACTURATION)
                .requestMatchers(HttpMethod.POST, LOCATAIRES + "/*/destruction", LOCATAIRES + "/*/destruction/approbation")
                .hasAuthority(DETRUIRE)
                .requestMatchers(HttpMethod.GET, ARRETS).hasAuthority(LIRE_ARRETS)
                .requestMatchers(HttpMethod.POST, ARRETS, ARRETS + "/*/retrait").hasAuthority(ADMINISTRER_ARRETS)
                .requestMatchers(HttpMethod.GET, ARRETS_PLANIFIES).access(ReglesAccesLocataire::sessionDeTenant);
    }

    /** Une session de la console de l'éditeur n'a pas de tenant : le bandeau d'un tenant ne la concerne pas (403). */
    static AuthorizationDecision sessionDeTenant(Supplier<? extends Authentication> authentification, RequestAuthorizationContext contexte) {
        boolean estTenant = authentification.get() instanceof JwtAuthenticationToken jeton
                && jeton.getToken().hasClaim(RevendicationsJeton.LOCATAIRE);
        return new AuthorizationDecision(estTenant);
    }
}
