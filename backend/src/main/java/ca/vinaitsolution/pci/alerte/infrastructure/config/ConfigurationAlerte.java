package ca.vinaitsolution.pci.alerte.infrastructure.config;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.AccuserAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.DeclarerPortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.DesignerParametresAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.EmettreAlertesGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.LeverPortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.ReprendrePortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.ValeursAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.port.AlerteLecture;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.LireParametresAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.ListerAlertesGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.ListerPortagesGestionnaire;
import ca.vinaitsolution.pci.alerte.domaine.port.AlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.surveillance.application.port.RepertoireCas;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.MettreContactsSousSuiviGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.RechercherContactsGestionnaire;
import ca.vinaitsolution.pci.parcours.application.port.CoPresences;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationAlerte {

    @Bean
    ValeursAlerteGestionnaire valeursAlerteGestionnaire(ValeursCatalogue catalogues) {
        return new ValeursAlerteGestionnaire(catalogues);
    }

    @Bean
    DeclarerPortageGestionnaire.Voisins voisinsPortage(RepertoirePatients patients, RepertoireCas cas, ValeursAlerteGestionnaire valeurs) {
        return new DeclarerPortageGestionnaire.Voisins(patients, cas, valeurs);
    }

    @Bean
    DeclarerPortageGestionnaire.Services servicesPortage(GenerateurIdentifiant generateur, Horloge horloge,
                                                         PublicateurEvenements publicateur) {
        return new DeclarerPortageGestionnaire.Services(generateur, horloge, publicateur);
    }

    @Bean
    DeclarerPortageGestionnaire declarerPortageGestionnaire(PortageRepository portages, ParametresAlerteRepository parametres,
                                                            DeclarerPortageGestionnaire.Voisins voisins,
                                                            DeclarerPortageGestionnaire.Services services) {
        return new DeclarerPortageGestionnaire(portages, parametres, voisins, services);
    }

    @Bean
    ReprendrePortageGestionnaire.Voisins voisinsReprisePortage(ValeursCatalogue catalogues, RepertoirePatients patients) {
        return new ReprendrePortageGestionnaire.Voisins(catalogues, patients);
    }

    @Bean
    ReprendrePortageGestionnaire reprendrePortageGestionnaire(PortageRepository portages, ParametresAlerteRepository parametres,
                                                              ReprendrePortageGestionnaire.Voisins voisins,
                                                              DeclarerPortageGestionnaire.Services services) {
        return new ReprendrePortageGestionnaire(portages, parametres, voisins, services);
    }

    @Bean
    LeverPortageGestionnaire.Services servicesLevee(Horloge horloge, PublicateurEvenements publicateur) {
        return new LeverPortageGestionnaire.Services(horloge, publicateur);
    }

    @Bean
    LeverPortageGestionnaire leverPortageGestionnaire(PortageRepository portages, ParametresAlerteRepository parametres,
                                                      ValeursAlerteGestionnaire valeurs, LeverPortageGestionnaire.Services services) {
        return new LeverPortageGestionnaire(portages, parametres, valeurs, services);
    }

    @Bean
    EmettreAlertesGestionnaire.Services servicesEmission(GenerateurIdentifiant generateur, Horloge horloge) {
        return new EmettreAlertesGestionnaire.Services(generateur, horloge);
    }

    @Bean
    EmettreAlertesGestionnaire emettreAlertesGestionnaire(PortageRepository portages, AlerteRepository alertes,
                                                          EmettreAlertesGestionnaire.Services services, PublicateurEvenements publicateur) {
        return new EmettreAlertesGestionnaire(portages, alertes, services, publicateur);
    }

    @Bean
    AccuserAlerteGestionnaire accuserAlerteGestionnaire(AlerteRepository alertes, PorteeUtilisateur portee, Horloge horloge) {
        return new AccuserAlerteGestionnaire(alertes, portee, horloge);
    }

    @Bean
    DesignerParametresAlerteGestionnaire designerParametresAlerteGestionnaire(ParametresAlerteRepository parametres,
                                                                              ValeursAlerteGestionnaire valeurs) {
        return new DesignerParametresAlerteGestionnaire(parametres, valeurs);
    }

    @Bean
    LireParametresAlerteGestionnaire lireParametresAlerteGestionnaire(ParametresAlerteRepository parametres,
                                                                      ValeursCatalogue catalogues, ValeursAlerteGestionnaire valeurs) {
        return new LireParametresAlerteGestionnaire(parametres, catalogues, valeurs);
    }

    @Bean
    ListerAlertesGestionnaire listerAlertesGestionnaire(AlerteLecture lecture, PorteeUtilisateur portee) {
        return new ListerAlertesGestionnaire(lecture, portee);
    }

    @Bean
    ListerPortagesGestionnaire listerPortagesGestionnaire(AlerteLecture lecture, RepertoirePatients patients,
                                                          EquivalencesPatients equivalences) {
        return new ListerPortagesGestionnaire(lecture, patients, equivalences);
    }

    @Bean
    RechercherContactsGestionnaire rechercherContactsGestionnaire(CoPresences presences, PortageRepository portages, Horloge horloge) {
        return new RechercherContactsGestionnaire(presences, portages, horloge);
    }

    @Bean
    MettreContactsSousSuiviGestionnaire mettreContactsSousSuiviGestionnaire(DeclarerPortageGestionnaire declaration, PortageRepository portages,
                                                                            Horloge horloge) {
        return new MettreContactsSousSuiviGestionnaire(declaration, portages, horloge);
    }
}
