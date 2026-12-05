package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.FournisseursIdentite;
import ca.vinaitsolution.pci.commun.application.port.RattachementIdentite;
import ca.vinaitsolution.pci.commun.application.port.RegistreLocataires;
import ca.vinaitsolution.pci.commun.application.port.VerificationCleExtraction;
import ca.vinaitsolution.pci.commun.infrastructure.proprietes.ProprietesEmetteurPlateforme;
import ca.vinaitsolution.pci.commun.infrastructure.securite.AccesReseauFournisseur;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurCleExtraction;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurControle;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurFournisseurs;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurLocataireActif;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurSujet;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurAudience;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurExpiration;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurPorteePlateforme;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ValidateurSujet;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Jetons hors développement (MT-12 a, ADR 0036) : ceux du fournisseur de chaque tenant, inscrit par l'éditeur au registre, et ceux de
 * l'émetteur de l'éditeur, qui n'ouvrent que la console plateforme. Signature, émetteur, audience et expiration toujours contrôlées.
 */
@Configuration
@Profile("!local & !test")
public class ConfigurationJetonOidc {

    /** Ce dont dépend le rattachement d'un jeton ou d'une clé d'extraction (ST-45) à un tenant. */
    record Tenants(FournisseursIdentite fournisseurs, RattachementIdentite rattachement, RegistreLocataires registre,
                   VerificationCleExtraction cles) {
    }

    @Bean
    Tenants tenantsOidc(FournisseursIdentite fournisseurs, RattachementIdentite rattachement, RegistreLocataires registre,
                        VerificationCleExtraction cles) {
        return new Tenants(fournisseurs, rattachement, registre, cles);
    }

    @Bean
    JwtDecoder decodeurJeton(ProprietesEmetteurPlateforme plateforme, Tenants tenants) {
        JwtDecoder fournisseurs = new DecodeurFournisseurs(tenants.fournisseurs(), tenants.rattachement(), new AccesReseauFournisseur(false),
                editeur(plateforme));
        return new DecodeurControle(new DecodeurLocataireActif(new DecodeurCleExtraction(fournisseurs, tenants.cles()), tenants.registre()));
    }

    private static JwtDecoder editeur(ProprietesEmetteurPlateforme plateforme) {
        NimbusJwtDecoder decodeur = NimbusJwtDecoder.withJwkSetUri(plateforme.clesPubliques()).build();
        decodeur.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(plateforme.emetteur()),
                new ValidateurExpiration(), ValidateurAudience.obligatoire(plateforme.audience()),
                new ValidateurSujet(plateforme.revendicationSujet()), new ValidateurPorteePlateforme(), new ValidateurLocataire()));
        return new DecodeurSujet(decodeur, plateforme.revendicationSujet());
    }
}
