package ca.vinaitsolution.pci.locataire.infrastructure.config;

import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.DefinirModulesLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.application.port.ModulesConnus;
import ca.vinaitsolution.pci.locataire.application.port.ModulesLocataireLecture;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireModulesLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.domaine.port.ModulesLocataireRepository;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.ApprouverDestructionGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.DemanderDestructionGestionnaire;
import ca.vinaitsolution.pci.locataire.application.port.EffacementTenant;
import ca.vinaitsolution.pci.locataire.application.port.TransactionPlateforme;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireDestructionGestionnaire;
import ca.vinaitsolution.pci.locataire.infrastructure.empreinte.adaptateur.EmpreinteAttestationAdaptateur;
import ca.vinaitsolution.pci.locataire.infrastructure.proprietes.ProprietesSauvegardes;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.InscrireLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.ReactiverLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.SuspendreLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireLocataireGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerLocatairesGestionnaire;
import ca.vinaitsolution.pci.locataire.domaine.port.DestructionRepository;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.commun.application.port.LicencesActives;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.AttribuerOffreGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.CreerOffreGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.ModifierOffreGestionnaire;
import ca.vinaitsolution.pci.locataire.application.port.OffreLecture;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireAbonnementGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerModulesConnusGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerOffresGestionnaire;
import ca.vinaitsolution.pci.locataire.application.validator.OffreValidator;
import ca.vinaitsolution.pci.locataire.domaine.port.OffreRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationLocataire {

    @Bean
    InscrireLocataireGestionnaire inscrireLocataireGestionnaire(LocataireRepository locataires,
                                                                GenerateurIdentifiant generateur) {
        return new InscrireLocataireGestionnaire(locataires, generateur);
    }

    @Bean
    SuspendreLocataireGestionnaire suspendreLocataireGestionnaire(LocataireRepository locataires) {
        return new SuspendreLocataireGestionnaire(locataires);
    }

    @Bean
    ReactiverLocataireGestionnaire reactiverLocataireGestionnaire(LocataireRepository locataires, DestructionRepository destructions) {
        return new ReactiverLocataireGestionnaire(locataires, destructions);
    }

    @Bean
    DefinirModulesLocataireGestionnaire definirModulesLocataireGestionnaire(ModulesConnus connus, ModulesLocataireRepository modules,
                                                                            OffreRepository offres) {
        return new DefinirModulesLocataireGestionnaire(connus, modules, offres);
    }

    @Bean
    OffreValidator offreValidator(ModulesConnus connus) {
        return new OffreValidator(connus);
    }

    @Bean
    CreerOffreGestionnaire creerOffreGestionnaire(OffreValidator validator, OffreRepository offres, GenerateurIdentifiant generateur) {
        return new CreerOffreGestionnaire(validator, offres, generateur);
    }

    @Bean
    ModifierOffreGestionnaire modifierOffreGestionnaire(OffreValidator validator, OffreRepository offres) {
        return new ModifierOffreGestionnaire(validator, offres);
    }

    @Bean
    AttribuerOffreGestionnaire attribuerOffreGestionnaire(ModulesConnus connus, OffreRepository offres, ModulesLocataireRepository modules,
                                                          LicencesActives licences) {
        return new AttribuerOffreGestionnaire(connus, offres, modules, licences);
    }

    @Bean
    ListerModulesConnusGestionnaire listerModulesConnusGestionnaire(ModulesConnus connus) {
        return new ListerModulesConnusGestionnaire(connus);
    }

    @Bean
    ListerOffresGestionnaire listerOffresGestionnaire(OffreLecture lecture) {
        return new ListerOffresGestionnaire(lecture);
    }

    @Bean
    LireAbonnementGestionnaire lireAbonnementGestionnaire(ModulesLocataireLecture registre, OffreLecture offres, LicencesActives licences) {
        return new LireAbonnementGestionnaire(registre, offres, licences);
    }

    @Bean
    LireModulesLocataireGestionnaire lireModulesLocataireGestionnaire(ModulesConnus connus, ModulesLocataireLecture lecture) {
        return new LireModulesLocataireGestionnaire(connus, lecture);
    }

    @Bean
    ListerLocatairesGestionnaire listerLocatairesGestionnaire(LocataireLecture lecture) {
        return new ListerLocatairesGestionnaire(lecture);
    }

    @Bean
    LireLocataireGestionnaire lireLocataireGestionnaire(LocataireLecture lecture) {
        return new LireLocataireGestionnaire(lecture);
    }

    @Bean
    DemanderDestructionGestionnaire demanderDestructionGestionnaire(LocataireRepository locataires, DestructionRepository destructions,
                                                                    Horloge horloge) {
        return new DemanderDestructionGestionnaire(locataires, destructions, horloge);
    }

    @Bean
    ApprouverDestructionGestionnaire.Services servicesDestruction(TransactionPlateforme transaction, Horloge horloge,
                                                                  ProprietesSauvegardes sauvegardes) {
        return new ApprouverDestructionGestionnaire.Services(transaction, horloge, new EmpreinteAttestationAdaptateur(
                EmpreinteAttestationAdaptateur.SHA_256), sauvegardes.retention());
    }

    @Bean
    ApprouverDestructionGestionnaire approuverDestructionGestionnaire(DestructionRepository destructions, EffacementTenant effacement,
                                                                      ApprouverDestructionGestionnaire.Services services) {
        return new ApprouverDestructionGestionnaire(destructions, effacement, services);
    }

    @Bean
    LireDestructionGestionnaire lireDestructionGestionnaire(DestructionRepository destructions) {
        return new LireDestructionGestionnaire(destructions);
    }
}
