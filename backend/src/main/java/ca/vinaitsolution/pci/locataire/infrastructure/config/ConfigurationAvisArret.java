package ca.vinaitsolution.pci.locataire.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.PublierAvisArretGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.RetirerAvisArretGestionnaire;
import ca.vinaitsolution.pci.locataire.application.port.ArretsEnVigueurLecture;
import ca.vinaitsolution.pci.locataire.application.port.AvisArretLecture;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireArretsEnVigueurGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerAvisArretGestionnaire;
import ca.vinaitsolution.pci.locataire.application.validator.AvisArretValidator;
import ca.vinaitsolution.pci.locataire.domaine.port.AvisArretRepository;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Gestionnaires des avis d'arrêt planifié (ST-41) : console plateforme et bandeau du tenant. */
@Configuration
public class ConfigurationAvisArret {

    @Bean
    PublierAvisArretGestionnaire publierAvisArretGestionnaire(LocataireRepository locataires, AvisArretRepository avis,
                                                              GenerateurIdentifiant generateur, Horloge horloge) {
        return new PublierAvisArretGestionnaire(new AvisArretValidator(locataires), avis, generateur, horloge);
    }

    @Bean
    RetirerAvisArretGestionnaire retirerAvisArretGestionnaire(AvisArretRepository avis, Horloge horloge) {
        return new RetirerAvisArretGestionnaire(avis, horloge);
    }

    @Bean
    ListerAvisArretGestionnaire listerAvisArretGestionnaire(AvisArretLecture lecture) {
        return new ListerAvisArretGestionnaire(lecture);
    }

    @Bean
    LireArretsEnVigueurGestionnaire lireArretsEnVigueurGestionnaire(ArretsEnVigueurLecture lecture, Horloge horloge) {
        return new LireArretsEnVigueurGestionnaire(lecture, horloge);
    }
}
