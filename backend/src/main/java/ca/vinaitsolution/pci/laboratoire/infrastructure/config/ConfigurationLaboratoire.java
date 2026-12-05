package ca.vinaitsolution.pci.laboratoire.infrastructure.config;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.laboratoire.application.commande.gestionnaire.DesignerParametresLaboratoireGestionnaire;
import ca.vinaitsolution.pci.laboratoire.application.commande.gestionnaire.RecevoirResultatGestionnaire;
import ca.vinaitsolution.pci.laboratoire.application.commande.gestionnaire.TraductionResultatGestionnaire;
import ca.vinaitsolution.pci.laboratoire.application.port.LaboratoireLecture;
import ca.vinaitsolution.pci.laboratoire.application.requete.gestionnaire.LireParametresLaboratoireGestionnaire;
import ca.vinaitsolution.pci.laboratoire.application.requete.gestionnaire.ListerResultatsGestionnaire;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ParametresLaboratoireRepository;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ResultatRepository;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationLaboratoire {

    @Bean
    TraductionResultatGestionnaire traductionResultatGestionnaire(ParametresLaboratoireRepository parametres,
                                                                  ValeursCatalogue catalogues) {
        return new TraductionResultatGestionnaire(parametres, catalogues);
    }

    @Bean
    RecevoirResultatGestionnaire.Services servicesReceptionResultat(GenerateurIdentifiant generateur, Horloge horloge,
                                                                     PublicateurEvenements publicateur) {
        return new RecevoirResultatGestionnaire.Services(generateur, horloge, publicateur);
    }

    @Bean
    RecevoirResultatGestionnaire recevoirResultatGestionnaire(ResultatRepository resultats,
                                                              TraductionResultatGestionnaire traduction,
                                                              RecevoirResultatGestionnaire.Services services) {
        return new RecevoirResultatGestionnaire(resultats, traduction, services);
    }

    @Bean
    DesignerParametresLaboratoireGestionnaire designerParametresLaboratoireGestionnaire(
            ParametresLaboratoireRepository parametres, ValeursCatalogue catalogues) {
        return new DesignerParametresLaboratoireGestionnaire(parametres, catalogues);
    }

    @Bean
    LireParametresLaboratoireGestionnaire lireParametresLaboratoireGestionnaire(ParametresLaboratoireRepository parametres,
                                                                                ValeursCatalogue catalogues) {
        return new LireParametresLaboratoireGestionnaire(parametres, catalogues);
    }

    @Bean
    ListerResultatsGestionnaire listerResultatsGestionnaire(LaboratoireLecture lecture, RepertoirePatients patients,
                                                            EquivalencesPatients equivalences) {
        return new ListerResultatsGestionnaire(lecture, patients, equivalences);
    }
}
