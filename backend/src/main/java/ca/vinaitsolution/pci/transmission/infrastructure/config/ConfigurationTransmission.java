package ca.vinaitsolution.pci.transmission.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DefinirDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.PreparerTransmissionGestionnaire;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.LireDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.ListerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.patient.application.port.DonneesDeclarationPatient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationTransmission {

    @Bean
    PreparerTransmissionGestionnaire preparerTransmissionGestionnaire(DesignationRepository designations, TransmissionRepository transmissions,
                                                                      GenerateurIdentifiant generateur, Horloge horloge) {
        return new PreparerTransmissionGestionnaire(designations, transmissions, generateur, horloge);
    }

    @Bean
    DistribuerTransmissionsGestionnaire.Services servicesDistribution(Horloge horloge, PublicateurEvenements publicateur) {
        return new DistribuerTransmissionsGestionnaire.Services(horloge, publicateur);
    }

    @Bean
    DistribuerTransmissionsGestionnaire distribuerTransmissionsGestionnaire(TransmissionRepository transmissions, CanalTransmission canal,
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
    ListerTransmissionsGestionnaire listerTransmissionsGestionnaire(TransmissionLecture lecture) {
        return new ListerTransmissionsGestionnaire(lecture);
    }
}
