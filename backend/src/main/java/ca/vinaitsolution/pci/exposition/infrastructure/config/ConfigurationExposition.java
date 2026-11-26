package ca.vinaitsolution.pci.exposition.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DeclarerExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DefinirDenombrementsGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DesignerTypesExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.RetirerExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ValeursExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.CalculerDenominateursGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.LireParametresExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.ListerExpositionsGestionnaire;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.parcours.application.port.PresenceSejours;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationExposition {

    @Bean
    ValeursExpositionGestionnaire valeursExpositionGestionnaire(ValeursCatalogue catalogues) {
        return new ValeursExpositionGestionnaire(catalogues);
    }

    @Bean
    DeclarerExpositionGestionnaire.Voisins voisinsExposition(RepertoirePatients patients, RepertoireInstallations installations,
                                                             ValeursExpositionGestionnaire valeurs, PorteeUtilisateur portee) {
        return new DeclarerExpositionGestionnaire.Voisins(patients, installations, valeurs, portee);
    }

    @Bean
    DeclarerExpositionGestionnaire.Services servicesExposition(GenerateurIdentifiant generateur, Horloge horloge) {
        return new DeclarerExpositionGestionnaire.Services(generateur, horloge);
    }

    @Bean
    DeclarerExpositionGestionnaire declarerExpositionGestionnaire(ExpositionRepository expositions,
                                                                  ParametresExpositionRepository parametres,
                                                                  DeclarerExpositionGestionnaire.Voisins voisins,
                                                                  DeclarerExpositionGestionnaire.Services services) {
        return new DeclarerExpositionGestionnaire(expositions, parametres, voisins, services);
    }

    @Bean
    RetirerExpositionGestionnaire retirerExpositionGestionnaire(ExpositionRepository expositions, PorteeUtilisateur portee,
                                                                Horloge horloge) {
        return new RetirerExpositionGestionnaire(expositions, portee, horloge);
    }

    @Bean
    DesignerTypesExpositionGestionnaire designerTypesExpositionGestionnaire(ParametresExpositionRepository parametres,
                                                                            ValeursExpositionGestionnaire valeurs) {
        return new DesignerTypesExpositionGestionnaire(parametres, valeurs);
    }

    @Bean
    DefinirDenombrementsGestionnaire definirDenombrementsGestionnaire(ParametresExpositionRepository parametres,
                                                                      ValeursExpositionGestionnaire valeurs) {
        return new DefinirDenombrementsGestionnaire(parametres, valeurs);
    }

    @Bean
    ListerExpositionsGestionnaire listerExpositionsGestionnaire(ExpositionLecture lecture, RepertoirePatients patients) {
        return new ListerExpositionsGestionnaire(lecture, patients);
    }

    @Bean
    LireParametresExpositionGestionnaire lireParametresExpositionGestionnaire(ParametresExpositionRepository parametres,
                                                                              ValeursCatalogue catalogues,
                                                                              ValeursExpositionGestionnaire valeurs) {
        return new LireParametresExpositionGestionnaire(parametres, catalogues, valeurs);
    }

    @Bean
    CalculerDenominateursGestionnaire calculerDenominateursGestionnaire(ParametresExpositionRepository parametres,
                                                                        ExpositionLecture lecture, PresenceSejours presence,
                                                                        PorteeUtilisateur portee) {
        return new CalculerDenominateursGestionnaire(parametres, lecture, presence, portee);
    }
}
