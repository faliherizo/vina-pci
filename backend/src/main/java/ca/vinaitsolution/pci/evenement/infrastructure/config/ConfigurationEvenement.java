package ca.vinaitsolution.pci.evenement.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.configuration.application.port.RepertoireFormulaires;
import ca.vinaitsolution.pci.evenement.application.commande.gestionnaire.ControleValeursGestionnaire;
import ca.vinaitsolution.pci.evenement.application.commande.gestionnaire.SaisirEvenementGestionnaire;
import ca.vinaitsolution.pci.evenement.application.port.EvenementLecture;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.ListerEvenementsGestionnaire;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.ListerFormulairesSaisieGestionnaire;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.RapporterEvenementsGestionnaire;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationEvenement {

    @Bean
    RapporterEvenementsGestionnaire rapporterEvenementsGestionnaire(MesureEvenements mesure, PorteeUtilisateur portee) {
        return new RapporterEvenementsGestionnaire(mesure, portee);
    }

    @Bean
    ControleValeursGestionnaire controleValeursGestionnaire(ValeursCatalogue catalogues) {
        return new ControleValeursGestionnaire(catalogues);
    }

    @Bean
    SaisirEvenementGestionnaire.Voisins voisinsEvenement(RepertoirePatients patients, RepertoireInstallations installations,
                                                         RepertoireFormulaires formulaires, PorteeUtilisateur portee) {
        return new SaisirEvenementGestionnaire.Voisins(patients, installations, formulaires, portee);
    }

    @Bean
    SaisirEvenementGestionnaire.Services servicesEvenement(GenerateurIdentifiant generateur, Horloge horloge) {
        return new SaisirEvenementGestionnaire.Services(generateur, horloge);
    }

    @Bean
    SaisirEvenementGestionnaire saisirEvenementGestionnaire(EvenementRepository evenements, SaisirEvenementGestionnaire.Voisins voisins,
                                                            ControleValeursGestionnaire controle, SaisirEvenementGestionnaire.Services services) {
        return new SaisirEvenementGestionnaire(evenements, voisins, controle, services);
    }

    @Bean
    ListerEvenementsGestionnaire listerEvenementsGestionnaire(EvenementLecture lecture, RepertoirePatients patients,
                                                              RepertoireFormulaires formulaires, ValeursCatalogue catalogues) {
        return new ListerEvenementsGestionnaire(lecture, patients, formulaires, catalogues);
    }

    @Bean
    ListerFormulairesSaisieGestionnaire listerFormulairesSaisieGestionnaire(RepertoireFormulaires formulaires, ValeursCatalogue catalogues) {
        return new ListerFormulairesSaisieGestionnaire(formulaires, catalogues);
    }
}
