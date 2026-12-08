package ca.vinaitsolution.pci.integration.infrastructure.config;

import ca.vinaitsolution.pci.alerte.application.port.RepriseDePortages;
import ca.vinaitsolution.pci.alerte.application.port.StatutPorteur;
import ca.vinaitsolution.pci.eclosion.application.port.RepriseDEclosions;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.CadreRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendreFichierCasGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendreFichierEclosionsGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendrePortagesGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendrePrecautionsGestionnaire;
import ca.vinaitsolution.pci.precaution.application.port.RepriseDePrecautions;
import ca.vinaitsolution.pci.precaution.application.port.StatutPrecautions;
import ca.vinaitsolution.pci.surveillance.application.port.RepriseDeCas;
import ca.vinaitsolution.pci.integration.application.port.RepriseLecture;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerRejetsRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerReprisesGestionnaire;
import ca.vinaitsolution.pci.integration.domaine.port.RepriseRepository;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.exposition.application.port.EnregistrementActes;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ChangerEtatConnecteurGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ChargerLotMigrationGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.CreerConnecteurGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.JournalMessagesGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.RapprochementPatientGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.RecevoirMessageGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementActesGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementAdtGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementDecesGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementFusionGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementMessageGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementOruGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementRendezVousGestionnaire;
import ca.vinaitsolution.pci.integration.application.port.IntegrationLecture;
import ca.vinaitsolution.pci.integration.application.port.LotMigrationLecture;
import ca.vinaitsolution.pci.integration.application.port.UniteDeTravail;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerConnecteursGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerExceptionsGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerLotsMigrationGestionnaire;
import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;
import ca.vinaitsolution.pci.integration.domaine.port.LotMigrationRepository;
import ca.vinaitsolution.pci.integration.domaine.port.MessageRepository;
import ca.vinaitsolution.pci.laboratoire.application.port.ReceptionResultats;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.mortalite.application.port.EnregistrementDeces;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementParcours;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementRendezVous;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.patient.application.port.FusionsPatients;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationIntegration {

    @Bean
    CreerConnecteurGestionnaire creerConnecteurGestionnaire(ConnecteurRepository connecteurs,
                                                            RepertoireInstallations installations,
                                                            TypeIdentifiantLecture types,
                                                            GenerateurIdentifiant generateur) {
        return new CreerConnecteurGestionnaire(connecteurs, installations, types, generateur);
    }

    @Bean
    ChangerEtatConnecteurGestionnaire changerEtatConnecteurGestionnaire(ConnecteurRepository connecteurs) {
        return new ChangerEtatConnecteurGestionnaire(connecteurs);
    }

    @Bean
    JournalMessagesGestionnaire journalMessagesGestionnaire(MessageRepository messages, GenerateurIdentifiant generateur,
                                                            Horloge horloge, PublicateurEvenements publicateur) {
        return new JournalMessagesGestionnaire(messages, generateur, horloge, publicateur);
    }

    @Bean
    RapprochementPatientGestionnaire rapprochementPatientGestionnaire(RepertoirePatients patients) {
        return new RapprochementPatientGestionnaire(patients);
    }

    @Bean
    TraitementDecesGestionnaire traitementDecesGestionnaire(RepertoireSejours sejours, EnregistrementDeces deces) {
        return new TraitementDecesGestionnaire(sejours, deces);
    }

    @Bean
    TraitementAdtGestionnaire traitementAdtGestionnaire(RepertoireInstallations installations,
                                                        RapprochementPatientGestionnaire rapprochement,
                                                        EnregistrementParcours parcours, TraitementDecesGestionnaire deces) {
        return new TraitementAdtGestionnaire(installations, rapprochement, parcours, deces);
    }

    @Bean
    TraitementOruGestionnaire traitementOruGestionnaire(RapprochementPatientGestionnaire rapprochement,
                                                        RepertoireSejours sejours, ReceptionResultats resultats) {
        return new TraitementOruGestionnaire(rapprochement, sejours, resultats);
    }

    @Bean
    TraitementFusionGestionnaire traitementFusionGestionnaire(RapprochementPatientGestionnaire rapprochement, FusionsPatients fusions) {
        return new TraitementFusionGestionnaire(rapprochement, fusions);
    }

    @Bean
    TraitementActesGestionnaire traitementActesGestionnaire(RepertoireInstallations installations,
                                                            RapprochementPatientGestionnaire rapprochement, EnregistrementActes actes) {
        return new TraitementActesGestionnaire(installations, rapprochement, actes);
    }

    @Bean
    TraitementRendezVousGestionnaire.Statuts statutsPatient(StatutPorteur porteur, StatutPrecautions precautions, Horloge horloge) {
        return new TraitementRendezVousGestionnaire.Statuts(porteur, precautions, horloge);
    }

    @Bean
    TraitementRendezVousGestionnaire traitementRendezVousGestionnaire(RepertoireInstallations installations,
                                                                      RapprochementPatientGestionnaire rapprochement,
                                                                      TraitementRendezVousGestionnaire.Statuts statuts,
                                                                      EnregistrementRendezVous rendezVous) {
        return new TraitementRendezVousGestionnaire(installations, rapprochement, statuts, rendezVous);
    }

    @Bean
    TraitementMessageGestionnaire.Activites activitesHorsSejour(TraitementActesGestionnaire actes,
                                                                TraitementRendezVousGestionnaire rendezVous) {
        return new TraitementMessageGestionnaire.Activites(actes, rendezVous);
    }

    @Bean
    TraitementMessageGestionnaire traitementMessageGestionnaire(TraitementAdtGestionnaire adt, TraitementOruGestionnaire oru,
                                                                TraitementFusionGestionnaire fusion,
                                                                TraitementMessageGestionnaire.Activites activites) {
        return new TraitementMessageGestionnaire(adt, oru, fusion, activites);
    }

    @Bean
    RecevoirMessageGestionnaire recevoirMessageGestionnaire(ConnecteurRepository connecteurs,
                                                            JournalMessagesGestionnaire journal,
                                                            TraitementMessageGestionnaire traitement,
                                                            UniteDeTravail uniteDeTravail) {
        return new RecevoirMessageGestionnaire(connecteurs, journal, traitement, uniteDeTravail);
    }

    @Bean
    ChargerLotMigrationGestionnaire chargerLotMigrationGestionnaire(ConnecteurRepository connecteurs, RecevoirMessageGestionnaire reception,
                                                                    LotMigrationRepository lots, ChargerLotMigrationGestionnaire.Outils outils) {
        return new ChargerLotMigrationGestionnaire(connecteurs, reception, lots, outils);
    }

    @Bean
    ChargerLotMigrationGestionnaire.Outils outilsLotMigration(Horloge horloge, GenerateurIdentifiant generateur) {
        return new ChargerLotMigrationGestionnaire.Outils(horloge, generateur);
    }

    @Bean
    ReprendrePortagesGestionnaire reprendrePortagesGestionnaire(CadreRepriseGestionnaire cadre, RepriseDePortages portages) {
        return new ReprendrePortagesGestionnaire(cadre, portages);
    }

    @Bean
    CadreRepriseGestionnaire cadreReprise(TypeIdentifiantLecture types, RepertoirePatients patients, RepriseRepository reprises,
                              ChargerLotMigrationGestionnaire.Outils outils) {
        return new CadreRepriseGestionnaire(types, patients, reprises, outils);
    }

    @Bean
    ReprendrePrecautionsGestionnaire reprendrePrecautionsGestionnaire(CadreRepriseGestionnaire cadre, RepriseDePrecautions precautions) {
        return new ReprendrePrecautionsGestionnaire(cadre, precautions);
    }

    @Bean
    ReprendreFichierCasGestionnaire reprendreFichierCasGestionnaire(CadreRepriseGestionnaire cadre, RepriseDeCas cas) {
        return new ReprendreFichierCasGestionnaire(cadre, cas);
    }

    @Bean
    ReprendreFichierEclosionsGestionnaire reprendreFichierEclosionsGestionnaire(CadreRepriseGestionnaire cadre,
                                                                                RepriseDEclosions eclosions) {
        return new ReprendreFichierEclosionsGestionnaire(cadre, eclosions);
    }

    @Bean
    ListerReprisesGestionnaire listerReprisesGestionnaire(RepriseLecture lecture) {
        return new ListerReprisesGestionnaire(lecture);
    }

    @Bean
    ListerRejetsRepriseGestionnaire listerRejetsRepriseGestionnaire(RepriseLecture lecture) {
        return new ListerRejetsRepriseGestionnaire(lecture);
    }

    @Bean
    ListerLotsMigrationGestionnaire listerLotsMigrationGestionnaire(LotMigrationLecture lecture) {
        return new ListerLotsMigrationGestionnaire(lecture);
    }

    @Bean
    ListerConnecteursGestionnaire listerConnecteursGestionnaire(IntegrationLecture lecture) {
        return new ListerConnecteursGestionnaire(lecture);
    }

    @Bean
    ListerExceptionsGestionnaire listerExceptionsGestionnaire(IntegrationLecture lecture) {
        return new ListerExceptionsGestionnaire(lecture);
    }
}
