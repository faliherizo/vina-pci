package ca.vinaitsolution.pci.transmission.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DefinirDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.PreparerTransmissionGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.SaisirTransmissionGestionnaire;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.LireDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.ListerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.patient.application.port.DonneesDeclarationPatient;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.PreparerTransmissionPortageGestionnaire;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur.CanalAdmissionAdaptateur;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur.CanalParDestinationAdaptateur;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur.CanalSiSpinAdaptateur;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class ConfigurationTransmission {

    @Bean
    PreparerTransmissionGestionnaire preparerTransmissionGestionnaire(DesignationRepository designations, TransmissionRepository transmissions,
                                                                      GenerateurIdentifiant generateur, Horloge horloge) {
        return new PreparerTransmissionGestionnaire(designations, transmissions, generateur, horloge);
    }

    @Bean
    DistribuerTransmissionsGestionnaire.Services servicesDistribution(Horloge horloge, PublicateurEvenements publicateur,
                                                                      DesignationRepository designations) {
        return new DistribuerTransmissionsGestionnaire.Services(horloge, publicateur, designations);
    }

    @Bean
    SaisirTransmissionGestionnaire saisirTransmissionGestionnaire(TransmissionRepository transmissions, Horloge horloge) {
        return new SaisirTransmissionGestionnaire(transmissions, horloge);
    }

    @Bean
    PreparerTransmissionPortageGestionnaire preparerTransmissionPortageGestionnaire(DesignationRepository designations,
                                                                                  TransmissionRepository transmissions,
                                                                                  RepertoireSejours sejours,
                                                                                  PreparerTransmissionPortageGestionnaire.Services services) {
        return new PreparerTransmissionPortageGestionnaire(designations, transmissions, sejours, services);
    }

    @Bean
    PreparerTransmissionPortageGestionnaire.Services servicesPreparationPortage(GenerateurIdentifiant generateur, Horloge horloge) {
        return new PreparerTransmissionPortageGestionnaire.Services(generateur, horloge);
    }

    /** ST-28 : un canal par destination (SI-SPIN, système d'admission). */
    @Bean
    CanalParDestinationAdaptateur canalParDestination(CanalSiSpinAdaptateur siSpin, CanalAdmissionAdaptateur admission) {
        return new CanalParDestinationAdaptateur(Map.of(DestinationTransmission.SI_SPIN.name(), siSpin, DestinationTransmission.ADMISSION.name(),
                admission));
    }

    @Bean
    DistribuerTransmissionsGestionnaire distribuerTransmissionsGestionnaire(TransmissionRepository transmissions, CanalParDestinationAdaptateur canal,
                                                                            DonneesDeclarationPatient patients,
                                                                            DistribuerTransmissionsGestionnaire.Services services) {
        return new DistribuerTransmissionsGestionnaire(transmissions, canal, patients, services);
    }

    @Bean
    DefinirDesignationGestionnaire definirDesignationGestionnaire(DesignationRepository designations) {
        return new DefinirDesignationGestionnaire(designations);
    }

    @Bean
    LireDesignationGestionnaire lireDesignationGestionnaire(DesignationRepository designations) {
        return new LireDesignationGestionnaire(designations);
    }

    @Bean
    ListerTransmissionsGestionnaire listerTransmissionsGestionnaire(TransmissionLecture lecture, PorteeUtilisateur portee) {
        return new ListerTransmissionsGestionnaire(lecture, portee);
    }
}
