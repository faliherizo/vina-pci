package ca.vinaitsolution.pci.mortalite.infrastructure.config;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.alerte.application.port.StatutPorteur;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.CompleterDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.DeclarerDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.RecevoirDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.RetirerDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.application.requete.gestionnaire.LireDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.requete.gestionnaire.RapporterMortaliteGestionnaire;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.DesignationsCatalogues;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationMortalite {

    @Bean
    DeclarerDecesGestionnaire.Voisins voisinsMortalite(RepertoirePatients patients, RepertoireInstallations installations,
                                                       PorteeUtilisateur portee) {
        return new DeclarerDecesGestionnaire.Voisins(patients, installations, portee);
    }

    @Bean
    DeclarerDecesGestionnaire.Services servicesMortalite(GenerateurIdentifiant generateur, Horloge horloge) {
        return new DeclarerDecesGestionnaire.Services(generateur, horloge);
    }

    @Bean
    DeclarerDecesGestionnaire declarerDecesGestionnaire(DecesRepository deces, DeclarerDecesGestionnaire.Voisins voisins,
                                                        DeclarerDecesGestionnaire.Services services) {
        return new DeclarerDecesGestionnaire(deces, voisins, services);
    }

    @Bean
    RetirerDecesGestionnaire retirerDecesGestionnaire(DecesRepository deces, PorteeUtilisateur portee, Horloge horloge) {
        return new RetirerDecesGestionnaire(deces, portee, horloge);
    }

    @Bean
    CompleterDecesGestionnaire completerDecesGestionnaire(DecesRepository deces, PorteeUtilisateur portee, Horloge horloge) {
        return new CompleterDecesGestionnaire(deces, portee, horloge);
    }

    @Bean
    RecevoirDecesGestionnaire recevoirDecesGestionnaire(DecesRepository deces, DesignationsCatalogues designations,
                                                        ValeursCatalogue catalogues, DeclarerDecesGestionnaire.Services services) {
        return new RecevoirDecesGestionnaire(deces, new RecevoirDecesGestionnaire.Correspondances(designations, catalogues), services);
    }

    @Bean
    LireDecesGestionnaire lireDecesGestionnaire(RegistreDeces registre, PorteeUtilisateur portee, RepertoirePatients patients,
                                                EquivalencesPatients equivalences) {
        return new LireDecesGestionnaire(registre, portee, patients, equivalences);
    }

    @Bean
    RapporterMortaliteGestionnaire rapporterMortaliteGestionnaire(RegistreDeces registre, DiagnosticsPatients diagnostics,
                                                                  StatutPorteur statut, PorteeUtilisateur portee) {
        return new RapporterMortaliteGestionnaire(registre, diagnostics, statut, portee);
    }
}
