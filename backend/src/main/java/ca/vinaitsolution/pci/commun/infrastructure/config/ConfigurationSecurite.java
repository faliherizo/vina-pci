package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.ResolutionPermissions;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ConvertisseurJeton;
import ca.vinaitsolution.pci.commun.infrastructure.securite.FiltreModules;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import ca.vinaitsolution.pci.commun.infrastructure.web.ContexteJournalFiltre;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.List;

/**
 * Refus par défaut : chaque module ajoute ses routes ({@link ReglesAcces}), tout le reste est refusé. API sans session ni
 * cookie (jeton porteur), donc sans CSRF. Les refus de sécurité passent par {@code TraitementErreursController} pour garder
 * un seul format d'erreur (RFC 9457).
 */
@Configuration
public class ConfigurationSecurite {

    @Bean
    ConvertisseurJeton convertisseurJeton(ResolutionPermissions resolution, FiltreModules filtre) {
        return new ConvertisseurJeton(resolution, filtre);
    }

    @Bean
    SecurityFilterChain chaineSecurite(HttpSecurity http, List<ReglesAcces> regles, ConvertisseurJeton convertisseur,
                                       @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolveur)
            throws Exception {
        AuthenticationEntryPoint nonAuthentifie = (requete, reponse, exception) ->
                resolveur.resolveException(requete, reponse, null, exception);
        AccessDeniedHandler refuse = (requete, reponse, exception) ->
                resolveur.resolveException(requete, reponse, null, exception);
        http.csrf(AbstractHttpConfigurer::disable)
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
                .addFilterAfter(new ContexteJournalFiltre(), BearerTokenAuthenticationFilter.class);
        return http.build();
    }
}
