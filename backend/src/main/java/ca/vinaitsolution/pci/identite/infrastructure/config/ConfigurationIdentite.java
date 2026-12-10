package ca.vinaitsolution.pci.identite.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.PlafondLicences;
import ca.vinaitsolution.pci.commun.application.port.RegistreLocataires;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.AttribuerRoleGestionnaire;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.ChangerEtatUtilisateurGestionnaire;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.CreerRoleGestionnaire;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.InscrireUtilisateurGestionnaire;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.ModifierRoleGestionnaire;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.RetirerAttributionGestionnaire;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.RetirerRoleGestionnaire;
import ca.vinaitsolution.pci.identite.application.port.AccesLecture;
import ca.vinaitsolution.pci.identite.application.port.InstallationsDuTenant;
import ca.vinaitsolution.pci.identite.application.port.PermissionsConnues;
import ca.vinaitsolution.pci.identite.application.requete.gestionnaire.ListerAttributionsGestionnaire;
import ca.vinaitsolution.pci.identite.application.requete.gestionnaire.ListerPermissionsConnuesGestionnaire;
import ca.vinaitsolution.pci.identite.application.requete.gestionnaire.ListerRolesGestionnaire;
import ca.vinaitsolution.pci.identite.application.requete.gestionnaire.ListerUtilisateursGestionnaire;
import ca.vinaitsolution.pci.identite.application.requete.gestionnaire.ResoudrePermissionsGestionnaire;
import ca.vinaitsolution.pci.identite.application.validator.AttribuerRoleValidator;
import ca.vinaitsolution.pci.identite.application.validator.CreerRoleValidator;
import ca.vinaitsolution.pci.identite.application.validator.ModifierRoleValidator;
import ca.vinaitsolution.pci.identite.domaine.port.AttributionRepository;
import ca.vinaitsolution.pci.identite.domaine.port.RoleRepository;
import ca.vinaitsolution.pci.identite.domaine.port.UtilisateurRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationIdentite {

    @Bean
    CreerRoleGestionnaire creerRoleGestionnaire(PermissionsConnues permissions, RoleRepository roles,
                                                GenerateurIdentifiant generateur) {
        return new CreerRoleGestionnaire(new CreerRoleValidator(permissions), roles, generateur);
    }

    @Bean
    InscrireUtilisateurGestionnaire inscrireUtilisateurGestionnaire(UtilisateurRepository utilisateurs,
                                                                    GenerateurIdentifiant generateur, PlafondLicences plafond) {
        return new InscrireUtilisateurGestionnaire(utilisateurs, generateur, plafond);
    }

    @Bean
    ChangerEtatUtilisateurGestionnaire changerEtatUtilisateurGestionnaire(UtilisateurRepository utilisateurs,
                                                                          PlafondLicences plafond) {
        return new ChangerEtatUtilisateurGestionnaire(utilisateurs, plafond);
    }

    @Bean
    AttribuerRoleValidator attribuerRoleValidator(UtilisateurRepository utilisateurs, RoleRepository roles,
                                                  InstallationsDuTenant installations, RegistreLocataires registre) {
        return new AttribuerRoleValidator(utilisateurs, roles, installations, registre);
    }

    @Bean
    AttribuerRoleGestionnaire attribuerRoleGestionnaire(AttribuerRoleValidator validator,
                                                        AttributionRepository attributions,
                                                        GenerateurIdentifiant generateur) {
        return new AttribuerRoleGestionnaire(validator, attributions, generateur);
    }

    @Bean
    ModifierRoleGestionnaire modifierRoleGestionnaire(PermissionsConnues permissions, RoleRepository roles,
                                                      AttributionRepository attributions) {
        return new ModifierRoleGestionnaire(new ModifierRoleValidator(permissions, roles, attributions), roles);
    }

    @Bean
    RetirerRoleGestionnaire retirerRoleGestionnaire(RoleRepository roles, AttributionRepository attributions) {
        return new RetirerRoleGestionnaire(roles, attributions);
    }

    @Bean
    RetirerAttributionGestionnaire retirerAttributionGestionnaire(AttributionRepository attributions) {
        return new RetirerAttributionGestionnaire(attributions);
    }

    @Bean
    ListerPermissionsConnuesGestionnaire listerPermissionsConnuesGestionnaire(PermissionsConnues permissions) {
        return new ListerPermissionsConnuesGestionnaire(permissions);
    }

    @Bean
    ListerRolesGestionnaire listerRolesGestionnaire(AccesLecture lecture) {
        return new ListerRolesGestionnaire(lecture);
    }

    @Bean
    ListerUtilisateursGestionnaire listerUtilisateursGestionnaire(AccesLecture lecture) {
        return new ListerUtilisateursGestionnaire(lecture);
    }

    @Bean
    ListerAttributionsGestionnaire listerAttributionsGestionnaire(AccesLecture lecture) {
        return new ListerAttributionsGestionnaire(lecture);
    }

    @Bean
    ResoudrePermissionsGestionnaire resoudrePermissionsGestionnaire(AccesLecture lecture, RegistreLocataires registre) {
        return new ResoudrePermissionsGestionnaire(lecture, registre);
    }
}
