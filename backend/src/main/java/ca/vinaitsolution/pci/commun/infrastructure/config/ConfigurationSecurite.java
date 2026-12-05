package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.ResolutionPermissions;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ConvertisseurJeton;
import ca.vinaitsolution.pci.commun.infrastructure.securite.FiltrePorteeExtraction;
import ca.vinaitsolution.pci.commun.infrastructure.securite.FiltreModules;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.commun.infrastructure.securite.TraitementRefusAcces;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.firewall.RequestRejectedHandler;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.security.web.header.writers.CrossOriginEmbedderPolicyHeaderWriter.CrossOriginEmbedderPolicy;
import org.springframework.security.web.header.writers.CrossOriginOpenerPolicyHeaderWriter.CrossOriginOpenerPolicy;
import org.springframework.security.web.header.writers.CrossOriginResourcePolicyHeaderWriter.CrossOriginResourcePolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import ca.vinaitsolution.pci.commun.infrastructure.web.ContexteJournalFiltre;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.List;

/**
 * Refus par défaut : chaque module ajoute ses routes ({@link ReglesAcces}), tout le reste est refusé. Réponses isolées par origine
 * (COOP, CORP, COEP) et sans API matérielle du navigateur. API sans session ni
 * cookie (jeton porteur), donc sans CSRF. Les refus de sécurité passent par {@code TraitementErreursController} pour garder
 * un seul format d'erreur (RFC 9457).
 */
@Configuration
public class ConfigurationSecurite {

    /** Aucune API matérielle du navigateur ; même politique que le client Web (tests de pénétration, ZAP, 22 novembre 2026). */
    static final String POLITIQUE_PERMISSIONS = "accelerometer=(), camera=(), geolocation=(), gyroscope=(), magnetometer=(), microphone=(), "
            + "payment=(), usb=()";

    /**
     * Pare-feu des requêtes (tests de pénétration, ZAP, 22 novembre 2026) : aucun caractère nul dans une valeur de paramètre, sur toutes
     * les routes, avant tout traitement (PostgreSQL le refuse ; une requête piégée finissait en erreur 500). Le refus passe par
     * {@code TraitementErreursController} : 400 au format RFC 9457, comme toute requête illisible.
     */
    @Bean
    WebSecurityCustomizer pareFeuRequetes(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolveur) {
        StrictHttpFirewall pareFeu = new StrictHttpFirewall();
        pareFeu.setAllowedParameterValues(valeur -> valeur.indexOf('\u0000') < 0);
        RequestRejectedHandler refus = (requete, reponse, exception) -> resolveur.resolveException(requete, reponse, null, exception);
        return web -> web.httpFirewall(pareFeu).requestRejectedHandler(refus);
    }

    @Bean
    ConvertisseurJeton convertisseurJeton(ResolutionPermissions resolution, FiltreModules filtre) {
        return new ConvertisseurJeton(resolution, filtre);
    }

    @Bean
    TraitementRefusAcces traitementRefusAcces(JournalSiem siem,
                                              @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolveur) {
        return new TraitementRefusAcces(siem, resolveur);
    }

    /**
     * Refus rendus au format commun et filtre de la portée d'extraction (ST-45). Le filtre n'est pas lui-même un bean : Spring Boot
     * l'inscrirait aussi hors de la chaîne de sécurité.
     */
    record Gardes(TraitementRefusAcces refus, FiltrePorteeExtraction extraction) {
    }

    @Bean
    Gardes gardes(TraitementRefusAcces refus, JournalSiem siem) {
        return new Gardes(refus, new FiltrePorteeExtraction(refus, siem));
    }

    @Bean
    SecurityFilterChain chaineSecurite(HttpSecurity http, List<ReglesAcces> regles, ConvertisseurJeton convertisseur, Gardes gardes)
            throws Exception {
        TraitementRefusAcces refus = gardes.refus();
        AuthenticationEntryPoint nonAuthentifie = refus;
        AccessDeniedHandler refuse = refus;
        http.csrf(AbstractHttpConfigurer::disable)
                .headers(entetes -> entetes
                        .crossOriginOpenerPolicy(politique -> politique.policy(CrossOriginOpenerPolicy.SAME_ORIGIN))
                        .crossOriginResourcePolicy(politique -> politique.policy(CrossOriginResourcePolicy.SAME_ORIGIN))
                        .crossOriginEmbedderPolicy(politique -> politique.policy(CrossOriginEmbedderPolicy.REQUIRE_CORP))
                        .permissionsPolicyHeader(politique -> politique.policy(POLITIQUE_PERMISSIONS)))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorisations -> {
                    regles.forEach(regle -> regle.appliquer(autorisations));
                    autorisations.anyRequest().denyAll();
                })
                .oauth2ResourceServer(serveur -> serveur
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertisseur))
                        .authenticationEntryPoint(nonAuthentifie)
                        .accessDeniedHandler(refuse))
                .exceptionHandling(erreurs -> erreurs.authenticationEntryPoint(nonAuthentifie).accessDeniedHandler(refuse))
                .addFilterAfter(new ContexteJournalFiltre(), BearerTokenAuthenticationFilter.class)
                .addFilterAfter(gardes.extraction(), ContexteJournalFiltre.class);
        return http.build();
    }
}
