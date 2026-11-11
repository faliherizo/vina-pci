package ca.vinaitsolution.pci.locataire.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.InscrireLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.ReactiverLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.SuspendreLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerLocatairesGestionnaire;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationLocataire {

    @Bean
    InscrireLocataireGestionnaire inscrireLocataireGestionnaire(LocataireRepository locataires,
                                                                GenerateurIdentifiant generateur) {
        return new InscrireLocataireGestionnaire(locataires, generateur);
    }

    @Bean
    SuspendreLocataireGestionnaire suspendreLocataireGestionnaire(LocataireRepository locataires) {
        return new SuspendreLocataireGestionnaire(locataires);
    }

    @Bean
    ReactiverLocataireGestionnaire reactiverLocataireGestionnaire(LocataireRepository locataires) {
        return new ReactiverLocataireGestionnaire(locataires);
    }

    @Bean
    ListerLocatairesGestionnaire listerLocatairesGestionnaire(LocataireLecture lecture) {
        return new ListerLocatairesGestionnaire(lecture);
    }

    @Bean
    LireLocataireGestionnaire lireLocataireGestionnaire(LocataireLecture lecture) {
        return new LireLocataireGestionnaire(lecture);
    }
}
