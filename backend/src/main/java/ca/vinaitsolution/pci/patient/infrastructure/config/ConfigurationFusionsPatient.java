package ca.vinaitsolution.pci.patient.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.DefusionnerPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.FusionnerPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.application.port.FusionLecture;
import ca.vinaitsolution.pci.patient.application.port.PatientLecture;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.ListerDossiersReunisGestionnaire;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.ListerFusionsPatientGestionnaire;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Cas d'utilisation des fusions de dossiers (ST-38, ADR 0041). */
@Configuration
public class ConfigurationFusionsPatient {

    @Bean
    FusionnerPatientsGestionnaire fusionnerPatientsGestionnaire(FusionRepository fusions, Horloge horloge,
                                                                GenerateurIdentifiant generateur) {
        return new FusionnerPatientsGestionnaire(fusions, horloge, generateur);
    }

    @Bean
    DefusionnerPatientsGestionnaire defusionnerPatientsGestionnaire(FusionRepository fusions, Horloge horloge) {
        return new DefusionnerPatientsGestionnaire(fusions, horloge);
    }

    @Bean
    ListerFusionsPatientGestionnaire listerFusionsPatientGestionnaire(PatientLecture patients, FusionLecture fusions) {
        return new ListerFusionsPatientGestionnaire(patients, fusions);
    }

    @Bean
    ListerDossiersReunisGestionnaire listerDossiersReunisGestionnaire(FusionRepository fusions) {
        return new ListerDossiersReunisGestionnaire(fusions);
    }
}
