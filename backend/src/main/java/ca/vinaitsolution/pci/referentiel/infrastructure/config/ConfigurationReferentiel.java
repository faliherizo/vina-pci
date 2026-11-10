package ca.vinaitsolution.pci.referentiel.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.referentiel.application.commande.gestionnaire.ActiverTypeIdentifiantGestionnaire;
import ca.vinaitsolution.pci.referentiel.application.commande.gestionnaire.CreerTypeIdentifiantGestionnaire;
import ca.vinaitsolution.pci.referentiel.application.commande.gestionnaire.DesactiverTypeIdentifiantGestionnaire;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.requete.gestionnaire.ListerTypesIdentifiantGestionnaire;
import ca.vinaitsolution.pci.referentiel.application.requete.gestionnaire.VerifierIdentifiantGestionnaire;
import ca.vinaitsolution.pci.referentiel.application.validator.CreerTypeIdentifiantValidator;
import ca.vinaitsolution.pci.referentiel.domaine.politique.PolitiquesValidationIdentifiant;
import ca.vinaitsolution.pci.referentiel.domaine.port.TypeIdentifiantRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Câblage du module : seule cette classe choisit les implémentations (inversion des dépendances). */
@Configuration
public class ConfigurationReferentiel {

    @Bean
    PolitiquesValidationIdentifiant politiquesValidationIdentifiant() {
        return PolitiquesValidationIdentifiant.disponibles();
    }

    @Bean
    CreerTypeIdentifiantGestionnaire creerTypeIdentifiantGestionnaire(PolitiquesValidationIdentifiant politiques,
                                                                      TypeIdentifiantRepository types,
                                                                      GenerateurIdentifiant generateur) {
        return new CreerTypeIdentifiantGestionnaire(new CreerTypeIdentifiantValidator(politiques), types, generateur);
    }

    @Bean
    ActiverTypeIdentifiantGestionnaire activerTypeIdentifiantGestionnaire(TypeIdentifiantRepository types) {
        return new ActiverTypeIdentifiantGestionnaire(types);
    }

    @Bean
    DesactiverTypeIdentifiantGestionnaire desactiverTypeIdentifiantGestionnaire(TypeIdentifiantRepository types) {
        return new DesactiverTypeIdentifiantGestionnaire(types);
    }

    @Bean
    ListerTypesIdentifiantGestionnaire listerTypesIdentifiantGestionnaire(TypeIdentifiantLecture types) {
        return new ListerTypesIdentifiantGestionnaire(types);
    }

    @Bean
    VerifierIdentifiantGestionnaire verifierIdentifiantGestionnaire(TypeIdentifiantLecture types,
                                                                    PolitiquesValidationIdentifiant politiques) {
        return new VerifierIdentifiantGestionnaire(types, politiques);
    }
}
