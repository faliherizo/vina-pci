package ca.vinaitsolution.pci.precaution.infrastructure.config;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ReprendrePrecautionGestionnaire;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ContextePrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.DeclarerPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.DesignerParametresPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.LeverPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ValeursPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.port.PrecautionLecture;
import ca.vinaitsolution.pci.precaution.application.requete.gestionnaire.LireParametresPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.requete.gestionnaire.ListerPrecautionsGestionnaire;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationPrecaution {

    @Bean
    ValeursPrecautionGestionnaire valeursPrecautionGestionnaire(ParametresPrecautionRepository parametres,
                                                                ValeursCatalogue catalogues) {
        return new ValeursPrecautionGestionnaire(parametres, catalogues);
    }

    @Bean
    ContextePrecautionGestionnaire contextePrecautionGestionnaire(RepertoirePatients patients,
                                                                  RepertoireInstallations installations,
                                                                  PorteeUtilisateur portee) {
        return new ContextePrecautionGestionnaire(patients, installations, portee);
    }

    @Bean
    DeclarerPrecautionGestionnaire declarerPrecautionGestionnaire(PrecautionRepository precautions,
                                                                  ValeursPrecautionGestionnaire valeurs,
                                                                  ContextePrecautionGestionnaire contexte,
                                                                  GenerateurIdentifiant generateur) {
        return new DeclarerPrecautionGestionnaire(precautions, valeurs, contexte, generateur);
    }

    @Bean
    LeverPrecautionGestionnaire leverPrecautionGestionnaire(PrecautionRepository precautions,
                                                            ValeursPrecautionGestionnaire valeurs,
                                                            ContextePrecautionGestionnaire contexte) {
        return new LeverPrecautionGestionnaire(precautions, valeurs, contexte);
    }

    @Bean
    ReprendrePrecautionGestionnaire.Voisins voisinsReprisePrecaution(ValeursCatalogue catalogues, RepertoireInstallations installations,
                                                                    RepertoirePatients patients) {
        return new ReprendrePrecautionGestionnaire.Voisins(catalogues, installations, patients);
    }

    @Bean
    ReprendrePrecautionGestionnaire.Outils outilsReprisePrecaution(Horloge horloge, GenerateurIdentifiant generateur) {
        return new ReprendrePrecautionGestionnaire.Outils(horloge, generateur);
    }

    @Bean
    ReprendrePrecautionGestionnaire reprendrePrecautionGestionnaire(PrecautionRepository precautions,
                                                                    ParametresPrecautionRepository parametres,
                                                                    ReprendrePrecautionGestionnaire.Voisins voisins,
                                                                    ReprendrePrecautionGestionnaire.Outils outils) {
        return new ReprendrePrecautionGestionnaire(precautions, parametres, voisins, outils);
    }

    @Bean
    DesignerParametresPrecautionGestionnaire designerParametresPrecautionGestionnaire(
            ParametresPrecautionRepository parametres, ValeursCatalogue catalogues) {
        return new DesignerParametresPrecautionGestionnaire(parametres, catalogues);
    }

    @Bean
    LireParametresPrecautionGestionnaire lireParametresPrecautionGestionnaire(ParametresPrecautionRepository parametres,
                                                                              ValeursCatalogue catalogues,
                                                                              ValeursPrecautionGestionnaire valeurs) {
        return new LireParametresPrecautionGestionnaire(parametres, catalogues, valeurs);
    }

    @Bean
    ListerPrecautionsGestionnaire listerPrecautionsGestionnaire(PrecautionLecture lecture,
                                                                ContextePrecautionGestionnaire contexte,
                                                                EquivalencesPatients equivalences) {
        return new ListerPrecautionsGestionnaire(lecture, contexte, equivalences);
    }
}
