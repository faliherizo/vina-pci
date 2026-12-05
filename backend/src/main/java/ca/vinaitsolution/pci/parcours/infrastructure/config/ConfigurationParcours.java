package ca.vinaitsolution.pci.parcours.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.parcours.application.port.MesureReadmissions;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.CalculerReadmissionsGestionnaire;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.ListerSejoursInstallationGestionnaire;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.TraductionCliniqueGestionnaire;
import ca.vinaitsolution.pci.referentiel.application.port.DesignationsCatalogues;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.CompleterSejourGestionnaire;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.AdmettreGestionnaire;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.AnnulerGestionnaire;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.PasserGestionnaire;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.ListerSejoursGestionnaire;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationParcours {

    @Bean
    CompleterSejourGestionnaire completerSejourGestionnaire(SejourRepository sejours) {
        return new CompleterSejourGestionnaire(sejours);
    }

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
    ListerSejoursGestionnaire.Patients patientsDesSejours(RepertoirePatients patients, EquivalencesPatients equivalences) {
        return new ListerSejoursGestionnaire.Patients(patients, equivalences);
    }

    @Bean
    ListerSejoursGestionnaire listerSejoursGestionnaire(SejourLecture lecture, PorteeUtilisateur portee,
                                                        TraductionCliniqueGestionnaire traduction, ListerSejoursGestionnaire.Patients patients) {
        return new ListerSejoursGestionnaire(lecture, portee, traduction, patients);
    }

    @Bean
    ListerSejoursInstallationGestionnaire listerSejoursInstallationGestionnaire(SejourLecture lecture, PorteeUtilisateur portee,
                                                                                TraductionCliniqueGestionnaire traduction, Horloge horloge) {
        return new ListerSejoursInstallationGestionnaire(lecture, portee, traduction, horloge);
    }

    @Bean
    CalculerReadmissionsGestionnaire calculerReadmissionsGestionnaire(MesureReadmissions lecture, PorteeUtilisateur portee,
                                                                      DesignationsCatalogues designations, ValeursCatalogue catalogues) {
        return new CalculerReadmissionsGestionnaire(lecture, portee, designations, catalogues);
    }

    @Bean
    TraductionCliniqueGestionnaire traductionCliniqueGestionnaire(DesignationsCatalogues designations, ValeursCatalogue catalogues) {
        return new TraductionCliniqueGestionnaire(designations, catalogues);
    }
}
