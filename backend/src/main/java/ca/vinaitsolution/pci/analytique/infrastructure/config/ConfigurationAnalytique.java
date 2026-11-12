package ca.vinaitsolution.pci.analytique.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.CatalogueFormatsGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.CreerIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ExporterCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.FabriqueFormuleGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.PorteeAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ReviserIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ValeursAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerCourbeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ExporterResultatGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.LireParametresAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ListerIndicateursGestionnaire;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireDenominateurs;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.patient.application.port.IdentitesPatients;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ConfigurationAnalytique {

    @Bean
    ValeursAnalytiqueGestionnaire valeursAnalytiqueGestionnaire(ValeursCatalogue catalogues, StatistiquesCas statistiques,
                                                                RepertoireExpositions expositions) {
        return new ValeursAnalytiqueGestionnaire(catalogues, statistiques, expositions);
    }

    @Bean
    FabriqueFormuleGestionnaire fabriqueFormuleGestionnaire(ValeursAnalytiqueGestionnaire valeurs) {
        return new FabriqueFormuleGestionnaire(valeurs);
    }

    @Bean
    CreerIndicateurGestionnaire.Services servicesIndicateur(GenerateurIdentifiant generateur, Horloge horloge) {
        return new CreerIndicateurGestionnaire.Services(generateur, horloge);
    }

    @Bean
    CreerIndicateurGestionnaire creerIndicateurGestionnaire(IndicateurRepository indicateurs, FabriqueFormuleGestionnaire fabrique,
                                                            CreerIndicateurGestionnaire.Services services) {
        return new CreerIndicateurGestionnaire(indicateurs, fabrique, services);
    }

    @Bean
    ReviserIndicateurGestionnaire reviserIndicateurGestionnaire(IndicateurRepository indicateurs, FabriqueFormuleGestionnaire fabrique,
                                                                Horloge horloge) {
        return new ReviserIndicateurGestionnaire(indicateurs, fabrique, horloge);
    }

    @Bean
    PorteeAnalytiqueGestionnaire porteeAnalytiqueGestionnaire(PorteeUtilisateur portee) {
        return new PorteeAnalytiqueGestionnaire(portee);
    }

    @Bean
    CatalogueFormatsGestionnaire catalogueFormatsGestionnaire(List<FormatExport> formats) {
        return new CatalogueFormatsGestionnaire(formats);
    }

    @Bean
    ExporterCasGestionnaire.Voisins voisinsExport(IdentitesPatients identites, RepertoireInstallations installations,
                                                  ValeursAnalytiqueGestionnaire valeurs) {
        return new ExporterCasGestionnaire.Voisins(identites, installations, valeurs);
    }

    @Bean
    ExporterCasGestionnaire.Sortie sortieExport(CatalogueFormatsGestionnaire formats, PublicateurEvenements publicateur,
                                                GenerateurIdentifiant generateur) {
        return new ExporterCasGestionnaire.Sortie(formats, publicateur, generateur);
    }

    @Bean
    ExporterCasGestionnaire exporterCasGestionnaire(StatistiquesCas statistiques, ExporterCasGestionnaire.Voisins voisins,
                                                    ExporterCasGestionnaire.Sortie sortie, PorteeAnalytiqueGestionnaire portee) {
        return new ExporterCasGestionnaire(statistiques, voisins, sortie, portee);
    }

    @Bean
    ListerIndicateursGestionnaire listerIndicateursGestionnaire(IndicateurRepository indicateurs) {
        return new ListerIndicateursGestionnaire(indicateurs);
    }

    @Bean
    LireParametresAnalytiqueGestionnaire lireParametresAnalytiqueGestionnaire(ValeursAnalytiqueGestionnaire valeurs) {
        return new LireParametresAnalytiqueGestionnaire(valeurs);
    }

    @Bean
    CalculerIndicateurGestionnaire calculerIndicateurGestionnaire(IndicateurRepository indicateurs, StatistiquesCas statistiques,
                                                                  RepertoireDenominateurs denominateurs, PorteeAnalytiqueGestionnaire portee) {
        return new CalculerIndicateurGestionnaire(indicateurs, statistiques, denominateurs, portee);
    }

    @Bean
    CalculerCourbeGestionnaire calculerCourbeGestionnaire(StatistiquesCas statistiques, PorteeAnalytiqueGestionnaire portee) {
        return new CalculerCourbeGestionnaire(statistiques, portee);
    }

    @Bean
    ExporterResultatGestionnaire exporterResultatGestionnaire(CalculerIndicateurGestionnaire calcul, CatalogueFormatsGestionnaire formats,
                                                              RepertoireInstallations installations) {
        return new ExporterResultatGestionnaire(calcul, formats, installations);
    }
}
