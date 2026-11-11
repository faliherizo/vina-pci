package ca.vinaitsolution.pci.organisation.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.CreerInstallationGestionnaire;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.CreerUniteGestionnaire;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.FermerInstallationGestionnaire;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.DesignerCatalogueTypesGestionnaire;
import ca.vinaitsolution.pci.organisation.application.port.CataloguesReferentiel;
import ca.vinaitsolution.pci.organisation.application.port.TypesInstallation;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.LireParametresOrganisationGestionnaire;
import ca.vinaitsolution.pci.organisation.domaine.port.ParametresOrganisationRepository;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.ListerTypesInstallationGestionnaire;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.ListerInstallationsGestionnaire;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.ListerUnitesGestionnaire;
import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationOrganisation {

    @Bean
    CreerInstallationGestionnaire creerInstallationGestionnaire(InstallationRepository installations,
                                                                GenerateurIdentifiant generateur, Horloge horloge,
                                                                TypesInstallation types) {
        return new CreerInstallationGestionnaire(installations, generateur, horloge, types);
    }

    @Bean
    ListerTypesInstallationGestionnaire listerTypesInstallationGestionnaire(TypesInstallation types) {
        return new ListerTypesInstallationGestionnaire(types);
    }

    @Bean
    LireParametresOrganisationGestionnaire lireParametresOrganisationGestionnaire(
            ParametresOrganisationRepository parametres, CataloguesReferentiel catalogues) {
        return new LireParametresOrganisationGestionnaire(parametres, catalogues);
    }

    @Bean
    DesignerCatalogueTypesGestionnaire designerCatalogueTypesGestionnaire(ParametresOrganisationRepository parametres,
                                                                          CataloguesReferentiel catalogues) {
        return new DesignerCatalogueTypesGestionnaire(parametres, catalogues);
    }

    @Bean
    FermerInstallationGestionnaire fermerInstallationGestionnaire(InstallationRepository installations) {
        return new FermerInstallationGestionnaire(installations);
    }

    @Bean
    CreerUniteGestionnaire creerUniteGestionnaire(InstallationRepository installations, UniteRepository unites,
                                                  GenerateurIdentifiant generateur) {
        return new CreerUniteGestionnaire(installations, unites, generateur);
    }

    @Bean
    ListerInstallationsGestionnaire listerInstallationsGestionnaire(InstallationLecture installations, Horloge horloge) {
        return new ListerInstallationsGestionnaire(installations, horloge);
    }

    @Bean
    ListerUnitesGestionnaire listerUnitesGestionnaire(InstallationLecture installations, Horloge horloge) {
        return new ListerUnitesGestionnaire(installations, horloge);
    }
}
