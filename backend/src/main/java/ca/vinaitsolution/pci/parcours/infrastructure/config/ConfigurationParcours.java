package ca.vinaitsolution.pci.parcours.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.AdmettreGestionnaire;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.AnnulerGestionnaire;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.PasserGestionnaire;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.ListerSejoursGestionnaire;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationParcours {

    @Bean
    AdmettreGestionnaire admettreGestionnaire(SejourRepository sejours, GenerateurIdentifiant generateur,
                                              PublicateurEvenements publicateur) {
        return new AdmettreGestionnaire(sejours, generateur, publicateur);
    }

    @Bean
    PasserGestionnaire passerGestionnaire(SejourRepository sejours, PublicateurEvenements publicateur) {
        return new PasserGestionnaire(sejours, publicateur);
    }

    @Bean
    AnnulerGestionnaire annulerGestionnaire(SejourRepository sejours) {
        return new AnnulerGestionnaire(sejours);
    }

    @Bean
    ListerSejoursGestionnaire listerSejoursGestionnaire(SejourLecture lecture, PorteeUtilisateur portee) {
        return new ListerSejoursGestionnaire(lecture, portee);
    }
}
