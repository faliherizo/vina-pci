package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.RegistreLocataires;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurLocataireActif;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Jetons signés HS256 par un secret partagé : développement local et tests seulement (ArchitectureTest l'impose). En
 * production, le décodeur est celui du fournisseur d'identité du tenant ({@link ConfigurationJetonOidc}).
 */
@Configuration
@Profile({"local", "test"})
public class ConfigurationJetonDeveloppement {

    @Bean
    JwtDecoder decodeurJeton(@Value("${pci.securite.jeton.secret-developpement}") String secret,
                             RegistreLocataires registre) {
        NimbusJwtDecoder decodeur = NimbusJwtDecoder
                .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
                .build();
        decodeur.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefault(),
                new ValidateurLocataire(), new ValidateurLocataireActif(registre)));
        return decodeur;
    }
}
