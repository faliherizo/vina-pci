package ca.vinaitsolution.pci.exposition.infrastructure.config;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DeclarerExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DefinirDenombrementsGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DesignerTypesExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.NommageChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.RecevoirActesGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.RetirerExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ValeursExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.CalculerDenominateursGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.LireParametresExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.ListerExpositionsGestionnaire;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur.VentilationInterventionsAdaptateur;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.parcours.application.port.PresenceSejours;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.DesignationsCatalogues;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ConfigurationExposition {

    @Bean
    ValeursExpositionGestionnaire valeursExpositionGestionnaire(ValeursCatalogue catalogues) {
        return new ValeursExpositionGestionnaire(catalogues);
    }

    @Bean
    ChirurgiensGestionnaire chirurgiensGestionnaire(DesignationsCatalogues designations, ValeursCatalogue catalogues) {
        return new ChirurgiensGestionnaire(designations, catalogues);
    }

    /**
     * Port publié aux autres modules (ST-37, ADR 0046) : la ventilation de la persistance, qui ne connaît que des codes, dont les
     * chirurgiens sont nommés par le catalogue du tenant. Prioritaire sur l'adaptateur, qu'elle enveloppe.
     */
    @Bean
    @Primary
    VentilationInterventions ventilationInterventions(VentilationInterventionsAdaptateur codes, ChirurgiensGestionnaire chirurgiens) {
        return new NommageChirurgiensGestionnaire(codes, chirurgiens);
    }

    @Bean
    DeclarerExpositionGestionnaire.Catalogues cataloguesExposition(ValeursExpositionGestionnaire valeurs, ChirurgiensGestionnaire chirurgiens) {
        return new DeclarerExpositionGestionnaire.Catalogues(valeurs, chirurgiens);
    }

    @Bean
    DeclarerExpositionGestionnaire.Voisins voisinsExposition(RepertoirePatients patients, RepertoireInstallations installations,
                                                             DeclarerExpositionGestionnaire.Catalogues catalogues, PorteeUtilisateur portee) {
        return new DeclarerExpositionGestionnaire.Voisins(patients, installations, catalogues, portee);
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
    RecevoirActesGestionnaire.Correspondances correspondancesActes(ValeursCatalogue catalogues, ChirurgiensGestionnaire chirurgiens) {
        return new RecevoirActesGestionnaire.Correspondances(catalogues, chirurgiens);
    }

    @Bean
    RecevoirActesGestionnaire recevoirActesGestionnaire(ExpositionRepository expositions, ParametresExpositionRepository parametres,
                                                        RecevoirActesGestionnaire.Correspondances correspondances,
                                                        DeclarerExpositionGestionnaire.Services services) {
        return new RecevoirActesGestionnaire(expositions, parametres, correspondances, services);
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
    ListerExpositionsGestionnaire listerExpositionsGestionnaire(ExpositionLecture lecture, RepertoirePatients patients,
                                                                ChirurgiensGestionnaire chirurgiens,
                                                                EquivalencesPatients equivalences) {
        return new ListerExpositionsGestionnaire(lecture, patients, chirurgiens, equivalences);
    }

    @Bean
    LireParametresExpositionGestionnaire lireParametresExpositionGestionnaire(ParametresExpositionRepository parametres,
                                                                              ValeursCatalogue catalogues,
                                                                              ValeursExpositionGestionnaire valeurs,
                                                                              ChirurgiensGestionnaire chirurgiens) {
        return new LireParametresExpositionGestionnaire(parametres, catalogues, valeurs, chirurgiens);
    }

    @Bean
    CalculerDenominateursGestionnaire calculerDenominateursGestionnaire(ParametresExpositionRepository parametres,
                                                                        ExpositionLecture lecture, PresenceSejours presence,
                                                                        PorteeUtilisateur portee) {
        return new CalculerDenominateursGestionnaire(parametres, lecture, presence, portee);
    }
}
