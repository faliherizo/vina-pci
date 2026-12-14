package ca.vinaitsolution.pci.patient.infrastructure.config;

import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.ChiffrerNomsEnClairGestionnaire;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.CreerPatientGestionnaire;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementIdentifiants;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.port.NomsEnClair;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantProtegeLecture;
import ca.vinaitsolution.pci.patient.application.port.InstallationsPatient;
import ca.vinaitsolution.pci.patient.application.port.PatientLecture;
import ca.vinaitsolution.pci.patient.application.port.TypesIdentifiantPatient;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.ConsulterPatientGestionnaire;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.DemasquerIdentifiantGestionnaire;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.LireParametresPatientGestionnaire;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.RechercherPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.application.validator.CreerPatientValidator;
import ca.vinaitsolution.pci.patient.application.validator.SexeValidator;
import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.referentiel.application.port.DesignationsCatalogues;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.IdentifiantPatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.PatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.publication.adaptateur.DonneesDeclarationPatientAdaptateur;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Câblage du module patient : seule cette classe choisit les implémentations des ports. */
@Configuration
public class ConfigurationPatient {

    @Bean
    SexeValidator sexeValidator(DesignationsCatalogues designations, ValeursCatalogue catalogues) {
        return new SexeValidator(designations, catalogues);
    }

    @Bean
    CreerPatientValidator creerPatientValidator(TypesIdentifiantPatient types, InstallationsPatient installations,
                                                Horloge horloge, SexeValidator sexes) {
        return new CreerPatientValidator(types, installations, horloge, sexes);
    }

    @Bean
    LireParametresPatientGestionnaire lireParametresPatientGestionnaire(DesignationsCatalogues designations,
                                                                        ValeursCatalogue catalogues) {
        return new LireParametresPatientGestionnaire(designations, catalogues);
    }

    @Bean
    CreerPatientGestionnaire creerPatientGestionnaire(CreerPatientValidator validator,
                                                      ChiffrementIdentifiants chiffrement,
                                                      PatientRepository patients, GenerateurIdentifiant generateur) {
        return new CreerPatientGestionnaire(validator, chiffrement, patients, generateur);
    }

    @Bean
    ConsulterPatientGestionnaire consulterPatientGestionnaire(PatientLecture patients) {
        return new ConsulterPatientGestionnaire(patients);
    }

    @Bean
    RechercherPatientsGestionnaire rechercherPatientsGestionnaire(PatientLecture patients,
                                                                  TypesIdentifiantPatient types,
                                                                  ChiffrementIdentifiants chiffrement, ChiffrementNoms noms) {
        return new RechercherPatientsGestionnaire(patients, types, chiffrement, noms);
    }

    @Bean
    DemasquerIdentifiantGestionnaire demasquerIdentifiantGestionnaire(IdentifiantProtegeLecture identifiants,
                                                                      TypesIdentifiantPatient types,
                                                                      ChiffrementIdentifiants chiffrement,
                                                                      PublicateurEvenements evenements) {
        return new DemasquerIdentifiantGestionnaire(identifiants, types, chiffrement, evenements);
    }

    @Bean
    DonneesDeclarationPatientAdaptateur.Referentiel referentielDeclaration(DesignationsCatalogues designations, ValeursCatalogue valeurs) {
        return new DonneesDeclarationPatientAdaptateur.Referentiel(designations, valeurs);
    }

    @Bean
    DonneesDeclarationPatientAdaptateur.Lignes lignesDeclaration(PatientDepot patients, IdentifiantPatientDepot identifiants) {
        return new DonneesDeclarationPatientAdaptateur.Lignes(patients, identifiants);
    }

    @Bean
    public ChiffrerNomsEnClairGestionnaire chiffrerNomsEnClairGestionnaire(NomsEnClair enClair, ChiffrementNoms noms) {
        return new ChiffrerNomsEnClairGestionnaire(enClair, noms);
    }
}
