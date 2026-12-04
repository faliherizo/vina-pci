package ca.vinaitsolution.pci.analytique.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionInterventionsGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.CatalogueFormatsGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.CreerIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ExporterCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.FabriqueFormuleGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.PorteeAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ReviserIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ValeursAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.port.StrategieVentilation;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionPathogenesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionVentilationGestionnaire;
import ca.vinaitsolution.pci.laboratoire.application.port.CataloguesLaboratoire;
import ca.vinaitsolution.pci.laboratoire.application.port.HistoriqueResultats;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerCourbeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ComparerCourbesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ExporterResultatGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.LireParametresAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ListerIndicateursGestionnaire;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.DefinirExerciceGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerIndicateurVentileGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerVentilationParPeriodeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.GenererPeriodesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ListerExercicesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.VentilationParMissionGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionUnitesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.DefinirTranchesAgeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.LireTranchesAgeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.TauxGlobalSejourGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.VentilationParClienteleGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.VentilationParTrancheAgeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.VentilationParUniteGestionnaire;
import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;
import ca.vinaitsolution.pci.organisation.application.port.Clienteles;
import ca.vinaitsolution.pci.parcours.application.port.OccupationUnites;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;
import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;
import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireDenominateurs;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.port.TypesInstallation;
import ca.vinaitsolution.pci.patient.application.port.IdentitesPatients;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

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
    ComparerCourbesGestionnaire comparerCourbesGestionnaire(StatistiquesCas statistiques, PorteeAnalytiqueGestionnaire portee) {
        return new ComparerCourbesGestionnaire(statistiques, portee);
    }

    @Bean
    ExporterResultatGestionnaire exporterResultatGestionnaire(CalculerIndicateurGestionnaire calcul, CatalogueFormatsGestionnaire formats,
                                                              RepertoireInstallations installations) {
        return new ExporterResultatGestionnaire(calcul, formats, installations);
    }

    @Bean
    AttributionCasGestionnaire attributionCasGestionnaire(StatistiquesCas statistiques, VentilationSejours sejours) {
        return new AttributionCasGestionnaire(statistiques, sejours);
    }

    @Bean
    AttributionInterventionsGestionnaire attributionInterventionsGestionnaire(StatistiquesCas statistiques,
                                                                              VentilationInterventions interventions) {
        return new AttributionInterventionsGestionnaire(statistiques, interventions);
    }

    @Bean
    CalculerIndicateurVentileGestionnaire calculerIndicateurVentileGestionnaire(CalculerIndicateurGestionnaire calcul,
                                                                                AttributionVentilationGestionnaire attributions,
                                                                                ExerciceFinancierRepository exercices,
                                                                                PorteeAnalytiqueGestionnaire portee) {
        return new CalculerIndicateurVentileGestionnaire(calcul, attributions, exercices, portee);
    }

    @Bean
    CalculerVentilationParPeriodeGestionnaire calculerVentilationParPeriodeGestionnaire(CalculerIndicateurVentileGestionnaire ventilation,
                                                                                        ExerciceFinancierRepository exercices) {
        return new CalculerVentilationParPeriodeGestionnaire(ventilation, exercices);
    }

    @Bean
    AttributionVentilationGestionnaire attributions(AttributionCasGestionnaire sejours,
                                                                     AttributionInterventionsGestionnaire interventions,
                                                                     AttributionPathogenesGestionnaire pathogenes,
                                                                     StrategiesAutonomes autonomes) {
        return new AttributionVentilationGestionnaire(sejours, interventions, pathogenes, Map.<AxeVentilation, StrategieVentilation>of(
                AxeVentilation.MISSION, autonomes.missions(), AxeVentilation.UNITE, autonomes.unites(), AxeVentilation.CLIENTELE,
                autonomes.clienteles(), AxeVentilation.TRANCHE_AGE, autonomes.tranchesAge()));
    }

    /** Stratégies autonomes par axe (ST-36, ST-36 b) : un axe de plus s'ajoute ici, sans toucher à l'aiguillage du calcul. */
    record StrategiesAutonomes(VentilationParMissionGestionnaire missions, VentilationParUniteGestionnaire unites,
                               VentilationParClienteleGestionnaire clienteles, VentilationParTrancheAgeGestionnaire tranchesAge) {
    }

    @Bean
    StrategiesAutonomes strategiesAutonomes(VentilationParMissionGestionnaire missions, VentilationParUniteGestionnaire unites,
                                            VentilationParClienteleGestionnaire clienteles, VentilationParTrancheAgeGestionnaire tranchesAge) {
        return new StrategiesAutonomes(missions, unites, clienteles, tranchesAge);
    }

    @Bean
    TauxGlobalSejourGestionnaire tauxGlobalSejourGestionnaire(CalculerIndicateurGestionnaire calcul) {
        return new TauxGlobalSejourGestionnaire(calcul);
    }

    @Bean
    AttributionUnitesGestionnaire attributionUnitesGestionnaire(StatistiquesCas statistiques, OccupationUnites occupation) {
        return new AttributionUnitesGestionnaire(statistiques, occupation);
    }

    /** ST-36 b : ventilation par unité de soins, par clientèle de l'unité et par tranche d'âge. */
    @Bean
    VentilationParUniteGestionnaire ventilationParUniteGestionnaire(TauxGlobalSejourGestionnaire taux, AttributionUnitesGestionnaire attribution,
                                                                    InstallationLecture installations) {
        return new VentilationParUniteGestionnaire(taux, attribution, installations);
    }

    @Bean
    VentilationParClienteleGestionnaire ventilationParClienteleGestionnaire(TauxGlobalSejourGestionnaire taux,
                                                                            AttributionUnitesGestionnaire attribution,
                                                                            InstallationLecture installations, Clienteles clienteles) {
        return new VentilationParClienteleGestionnaire(taux, attribution, installations, clienteles);
    }

    @Bean
    VentilationParTrancheAgeGestionnaire ventilationParTrancheAgeGestionnaire(TauxGlobalSejourGestionnaire taux,
                                                                              AttributionCasGestionnaire attribution,
                                                                              TranchesAgeRepository tranches) {
        return new VentilationParTrancheAgeGestionnaire(taux, attribution, tranches);
    }

    @Bean
    LireTranchesAgeGestionnaire lireTranchesAgeGestionnaire(TranchesAgeRepository tranches) {
        return new LireTranchesAgeGestionnaire(tranches);
    }

    @Bean
    DefinirTranchesAgeGestionnaire definirTranchesAgeGestionnaire(TranchesAgeRepository tranches) {
        return new DefinirTranchesAgeGestionnaire(tranches);
    }

    /** ST-36 : ventilation par mission (type d'installation désigné), stratégie autonome de l'axe {@code MISSION}. */
    @Bean
    VentilationParMissionGestionnaire ventilationParMissionGestionnaire(CalculerIndicateurGestionnaire calcul,
                                                                        PorteeAnalytiqueGestionnaire portee,
                                                                        InstallationLecture installations, TypesInstallation types) {
        return new VentilationParMissionGestionnaire(calcul, portee, installations, types);
    }

    @Bean
    AttributionPathogenesGestionnaire attributionPathogenesGestionnaire(StatistiquesCas statistiques, HistoriqueResultats resultats,
                                                                        CataloguesLaboratoire catalogues, ValeursCatalogue valeurs) {
        return new AttributionPathogenesGestionnaire(statistiques, resultats, catalogues, valeurs);
    }

    @Bean
    DefinirExerciceGestionnaire definirExerciceGestionnaire(ExerciceFinancierRepository exercices, GenerateurIdentifiant generateur) {
        return new DefinirExerciceGestionnaire(exercices, generateur);
    }

    @Bean
    ListerExercicesGestionnaire listerExercicesGestionnaire(ExerciceFinancierRepository exercices) {
        return new ListerExercicesGestionnaire(exercices);
    }

    @Bean
    GenererPeriodesGestionnaire genererPeriodesGestionnaire() {
        return new GenererPeriodesGestionnaire();
    }
}
