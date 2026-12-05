package ca.vinaitsolution.pci.extraction.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.EmettreCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.VerifierCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerClesExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.infrastructure.secret.adaptateur.GenerateurSecretAdaptateur;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurSecret;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationExtraction {

    @Bean
    EmettreCleExtractionGestionnaire emettreCleExtractionGestionnaire(CleExtractionRepository cles, GenerateurSecret secrets,
                                                                      GenerateurIdentifiant identifiants, Horloge horloge) {
        return new EmettreCleExtractionGestionnaire(cles, secrets, identifiants, horloge);
    }

    @Bean
    RevoquerCleExtractionGestionnaire revoquerCleExtractionGestionnaire(CleExtractionRepository cles, Horloge horloge) {
        return new RevoquerCleExtractionGestionnaire(cles, horloge);
    }

    @Bean
    VerifierCleExtractionGestionnaire verifierCleExtractionGestionnaire(CleExtractionRepository cles, GenerateurSecret secrets,
                                                                        Horloge horloge) {
        return new VerifierCleExtractionGestionnaire(cles, secrets, horloge);
    }

    @Bean
    GenerateurSecret generateurSecret() {
        return new GenerateurSecretAdaptateur(GenerateurSecretAdaptateur.SHA_256);
    }

    @Bean
    ListerClesExtractionGestionnaire listerClesExtractionGestionnaire(ClesExtractionLecture lecture, Horloge horloge) {
        return new ListerClesExtractionGestionnaire(lecture, horloge);
    }
}
