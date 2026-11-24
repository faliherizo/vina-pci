package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.RegistreLocataires;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurSujet;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurLocataireActif;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurSujet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Jetons du fournisseur d'identité (Entra ID, AD FS, OIDC) : signature vérifiée par les clés publiées, émetteur et tenant
 * contrôlés ; sujet lu dans la revendication configurée (ST-14 : {@code preferred_username} pour Keycloak). Un émetteur par tenant
 * est l'objet de MT-02 ; le squelette en accepte un seul, configuré.
 */
@Configuration
@Profile("!local & !test")
public class ConfigurationJetonOidc {

    @Bean
    JwtDecoder decodeurJeton(@Value("${pci.securite.jeton.emetteur}") String emetteur,
                             @Value("${pci.securite.jeton.cles-publiques}") String clesPubliques,
                             @Value("${pci.securite.jeton.revendication-sujet:sub}") String revendicationSujet,
                             RegistreLocataires registre) {
        NimbusJwtDecoder decodeur = NimbusJwtDecoder.withJwkSetUri(clesPubliques).build();
        decodeur.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(emetteur),
                new ValidateurSujet(revendicationSujet), new ValidateurLocataire(), new ValidateurLocataireActif(registre)));
        return new DecodeurSujet(decodeur, revendicationSujet);
    }
}
