package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.RegistreLocataires;
import ca.vinaitsolution.pci.commun.infrastructure.proprietes.ProprietesFournisseurOidc;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurParEmetteur;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurSujet;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurEmetteurs;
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

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Jetons signés HS256 par un secret partagé : développement local et tests seulement (ArchitectureTest l'impose) ; s'y ajoutent, si
 * un royaume est configuré, ceux du fournisseur d'identité de démonstration (ST-14). En
 * production, le décodeur est celui du fournisseur d'identité du tenant ({@link ConfigurationJetonOidc}).
 */
@Configuration
@Profile({"local", "test"})
public class ConfigurationJetonDeveloppement {

    @Bean
    JwtDecoder decodeurJeton(@Value("${pci.securite.jeton.secret-developpement}") String secret,
                             RegistreLocataires registre, ProprietesFournisseurOidc fournisseur) {
        NimbusJwtDecoder decodeur = NimbusJwtDecoder
                .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
                .build();
        decodeur.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefault(),
                new ValidateurSujet(DecodeurSujet.SUB), new ValidateurLocataire(), new ValidateurLocataireActif(registre)));
        if (!fournisseur.estConfigure()) {
            return decodeur;
        }
        return new DecodeurParEmetteur(fournisseur.ensembleEmetteurs(), royaume(fournisseur, registre), decodeur);
    }

    /** ST-14 : jetons du royaume de démonstration (Keycloak), clés publiées, émetteurs listés, sujet de la revendication configurée. */
    private static JwtDecoder royaume(ProprietesFournisseurOidc fournisseur, RegistreLocataires registre) {
        NimbusJwtDecoder decodeur = NimbusJwtDecoder.withJwkSetUri(fournisseur.clesPubliques()).build();
        decodeur.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefault(),
                new ValidateurEmetteurs(fournisseur.ensembleEmetteurs()), new ValidateurSujet(fournisseur.revendicationSujet()),
                new ValidateurLocataire(), new ValidateurLocataireActif(registre)));
        return new DecodeurSujet(decodeur, fournisseur.revendicationSujet());
    }
}
