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
    DistribuerTransmissionsGestionnaire distribuerTransmissionsGestionnaire(TransmissionRepository transmissions, CanalTransmission canal,
                                                                            Horloge horloge) {
        return new DistribuerTransmissionsGestionnaire(transmissions, canal, horloge);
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
