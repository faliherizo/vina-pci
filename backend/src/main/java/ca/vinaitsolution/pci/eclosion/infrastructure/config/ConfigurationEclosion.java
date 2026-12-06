package ca.vinaitsolution.pci.eclosion.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.AjusterEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.CloturerEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.ContexteEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.DefinirReglesSignalGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.DesignerParametresEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.OuvrirEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.RattacherCasGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.ReprendreEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.ValeursEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.port.EclosionLecture;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.LireEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.LireParametresEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.ListerEclosionsGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.ListerSignauxGestionnaire;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.surveillance.application.port.ObservationCas;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationEclosion {

    @Bean
    ValeursEclosionGestionnaire valeursEclosionGestionnaire(ValeursCatalogue catalogues) {
        return new ValeursEclosionGestionnaire(catalogues);
    }

    @Bean
    ContexteEclosionGestionnaire.Voisins voisinsEclosion(RepertoireInstallations installations, ValeursEclosionGestionnaire valeurs,
                                                         PorteeUtilisateur portee) {
        return new ContexteEclosionGestionnaire.Voisins(installations, valeurs, portee);
    }

    @Bean
    ContexteEclosionGestionnaire contexteEclosionGestionnaire(EclosionRepository eclosions, ParametresEclosionRepository parametres,
                                                              ContexteEclosionGestionnaire.Voisins voisins) {
        return new ContexteEclosionGestionnaire(eclosions, parametres, voisins);
    }

    @Bean
    OuvrirEclosionGestionnaire.Services servicesOuvertureEclosion(GenerateurIdentifiant generateur, Horloge horloge) {
        return new OuvrirEclosionGestionnaire.Services(generateur, horloge);
    }

    @Bean
    OuvrirEclosionGestionnaire ouvrirEclosionGestionnaire(EclosionRepository eclosions, ContexteEclosionGestionnaire contexte,
                                                          OuvrirEclosionGestionnaire.Services services) {
        return new OuvrirEclosionGestionnaire(eclosions, contexte, services);
    }

    @Bean
    AjusterEclosionGestionnaire ajusterEclosionGestionnaire(EclosionRepository eclosions, ContexteEclosionGestionnaire contexte) {
        return new AjusterEclosionGestionnaire(eclosions, contexte);
    }

    @Bean
    RattacherCasGestionnaire rattacherCasGestionnaire(EclosionRepository eclosions, ContexteEclosionGestionnaire contexte,
                                                      ObservationCas observation, Horloge horloge) {
        return new RattacherCasGestionnaire(eclosions, contexte, observation, horloge);
    }

    @Bean
    CloturerEclosionGestionnaire cloturerEclosionGestionnaire(EclosionRepository eclosions, ContexteEclosionGestionnaire contexte,
                                                              ObservationCas observation, Horloge horloge) {
        return new CloturerEclosionGestionnaire(eclosions, contexte, observation, horloge);
    }

    @Bean
    ReprendreEclosionGestionnaire.Voisins voisinsRepriseEclosion(ValeursCatalogue catalogues, RepertoireInstallations installations) {
        return new ReprendreEclosionGestionnaire.Voisins(catalogues, installations);
    }

    @Bean
    ReprendreEclosionGestionnaire.Outils outilsRepriseEclosion(GenerateurIdentifiant generateur, Horloge horloge) {
        return new ReprendreEclosionGestionnaire.Outils(generateur, horloge);
    }

    @Bean
    ReprendreEclosionGestionnaire reprendreEclosionGestionnaire(EclosionRepository eclosions, ParametresEclosionRepository parametres,
                                                                ReprendreEclosionGestionnaire.Voisins voisins,
                                                                ReprendreEclosionGestionnaire.Outils outils) {
        return new ReprendreEclosionGestionnaire(eclosions, parametres, voisins, outils);
    }

    @Bean
    DesignerParametresEclosionGestionnaire designerParametresEclosionGestionnaire(ParametresEclosionRepository parametres,
                                                                                  ValeursEclosionGestionnaire valeurs) {
        return new DesignerParametresEclosionGestionnaire(parametres, valeurs);
    }

    @Bean
    DefinirReglesSignalGestionnaire definirReglesSignalGestionnaire(ParametresEclosionRepository parametres,
                                                                    ValeursEclosionGestionnaire valeurs) {
        return new DefinirReglesSignalGestionnaire(parametres, valeurs);
    }

    @Bean
    ListerEclosionsGestionnaire listerEclosionsGestionnaire(EclosionLecture lecture, PorteeUtilisateur portee) {
        return new ListerEclosionsGestionnaire(lecture, portee);
    }

    @Bean
    LireEclosionGestionnaire lireEclosionGestionnaire(EclosionRepository eclosions, ObservationCas observation,
                                                      PorteeUtilisateur portee) {
        return new LireEclosionGestionnaire(eclosions, observation, portee);
    }

    @Bean
    ListerSignauxGestionnaire listerSignauxGestionnaire(ParametresEclosionRepository parametres, EclosionRepository eclosions,
                                                        ObservationCas observation, PorteeUtilisateur portee) {
        return new ListerSignauxGestionnaire(parametres, eclosions, observation, portee);
    }

    @Bean
    LireParametresEclosionGestionnaire lireParametresEclosionGestionnaire(ParametresEclosionRepository parametres,
                                                                          ValeursCatalogue catalogues,
                                                                          ValeursEclosionGestionnaire valeurs) {
        return new LireParametresEclosionGestionnaire(parametres, catalogues, valeurs);
    }
}
