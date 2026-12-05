package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionInterventionsGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionPathogenesGestionnaire;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionMemoire;
import ca.vinaitsolution.pci.exposition.doublure.VentilationInterventionsMemoire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.CatalogueFormatsGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.CreerIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.DefinirExerciceGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ExporterCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.FabriqueFormuleGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.PorteeAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ReviserIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ValeursAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionVentilationGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerCourbeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerIndicateurGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerIndicateurVentileGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerVentilationParPeriodeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ListerExercicesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ExporterResultatGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.LireParametresAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.ListerIndicateursGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.VentilationParMissionGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionUnitesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.TauxGlobalSejourGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.VentilationParClienteleGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.VentilationParTrancheAgeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.VentilationParUniteGestionnaire;
import ca.vinaitsolution.pci.analytique.doublure.ClientelesFixes;
import ca.vinaitsolution.pci.analytique.doublure.TranchesAgeMemoire;
import ca.vinaitsolution.pci.parcours.doublure.OccupationUnitesMemoire;
import ca.vinaitsolution.pci.parcours.doublure.SejourRepositoryMemoire;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;
import ca.vinaitsolution.pci.analytique.application.port.StrategieVentilation;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieFormuleVue;
import ca.vinaitsolution.pci.analytique.doublure.AnalytiqueFabrique;
import ca.vinaitsolution.pci.analytique.doublure.ExerciceMemoire;
import ca.vinaitsolution.pci.analytique.doublure.FormatFixe;
import ca.vinaitsolution.pci.analytique.doublure.IndicateurMemoire;
import ca.vinaitsolution.pci.analytique.doublure.MissionsFixes;
import ca.vinaitsolution.pci.analytique.doublure.SejoursVentilesFixes;
import ca.vinaitsolution.pci.analytique.doublure.VoisinsAnalytiqueFixes;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.NommageChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionsFixes;
import ca.vinaitsolution.pci.patient.doublure.CataloguesPatientFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Montage des gestionnaires analytiques sur doublures (ST-08) : catalogues (programmes, états, types d'exposition) désignés, une
 * valeur en vigueur et une échue dans chacun, installation de Hull connue.
 */
final class MontageAnalytique {

    static final String EXPORT_NOMINATIF = "analytique.exporter-nominatif";
    static final String VENTILER_MEDECIN = "analytique.ventiler-medecin";

    final IndicateurMemoire memoire = new IndicateurMemoire();
    final VoisinsAnalytiqueFixes voisins = new VoisinsAnalytiqueFixes();
    final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    /** Référentiel des chirurgiens (ST-37) : catalogue désigné pour le rôle {@code exposition.chirurgien}. */
    final CataloguesPatientFixes chirurgiens = new CataloguesPatientFixes();
    final VoisinsCasFixes installations = new VoisinsCasFixes();
    final ExpositionsFixes expositions = new ExpositionsFixes();
    final FormatFixe csv = new FormatFixe(FormatFichier.CSV);
    final UUID hull = UUID.randomUUID();
    final UUID programme = AnalytiqueFabrique.PROGRAMME.valeur();
    final UUID confirme = AnalytiqueFabrique.CONFIRME.valeur();
    final UUID aValider = UUID.randomUUID();
    final UUID echu = UUID.randomUUID();
    final UUID ventilateur = AnalytiqueFabrique.VENTILATEUR.valeur();
    final ValeursAnalytiqueGestionnaire valeurs = new ValeursAnalytiqueGestionnaire(catalogues, voisins, expositions);
    final FabriqueFormuleGestionnaire fabrique = new FabriqueFormuleGestionnaire(valeurs);
    final CatalogueFormatsGestionnaire formats = new CatalogueFormatsGestionnaire(List.of(csv, new FormatFixe(FormatFichier.XLSX)));
    final MontageAnalytique.Portee portee = new Portee();
    final SejoursVentilesFixes sejours = new SejoursVentilesFixes();
    final ExpositionMemoire interventions = new ExpositionMemoire();
    final ExerciceMemoire exercices = new ExerciceMemoire();
    final MissionsFixes missions = new MissionsFixes();
    final SejourRepositoryMemoire sejoursParcours = new SejourRepositoryMemoire();
    final ClientelesFixes clienteles = new ClientelesFixes();
    final TranchesAgeMemoire tranches = new TranchesAgeMemoire();

    MontageAnalytique() {
        installations.installation(hull, true);
        UUID programmes = catalogues.catalogue("programme");
        catalogues.valeur(programmes, programme, true);
        catalogues.valeur(programmes, echu, false);
        UUID etats = catalogues.catalogue("etat-cas");
        catalogues.valeur(etats, confirme, true);
        catalogues.valeur(etats, aValider, true);
        voisins.catalogues(programmes, etats);
        UUID types = catalogues.catalogue("types-exposition");
        catalogues.valeur(types, ventilateur, true);
        expositions.designer(types.toString());
    }

    CreerIndicateurGestionnaire creation(IndicateurRepository depot) {
        return new CreerIndicateurGestionnaire(depot, fabrique, new CreerIndicateurGestionnaire.Services(UUID::randomUUID, horloge()));
    }

    ReviserIndicateurGestionnaire revision() {
        return new ReviserIndicateurGestionnaire(memoire, fabrique, horloge());
    }

    PorteeAnalytiqueGestionnaire porteeAnalytique() {
        return new PorteeAnalytiqueGestionnaire(portee);
    }

    CalculerIndicateurGestionnaire calcul() {
        return new CalculerIndicateurGestionnaire(memoire, voisins, voisins, porteeAnalytique());
    }

    CalculerCourbeGestionnaire courbe() {
        return new CalculerCourbeGestionnaire(voisins, porteeAnalytique());
    }

    ExporterResultatGestionnaire exportResultat() {
        return new ExporterResultatGestionnaire(calcul(), formats, installations);
    }

    ExporterCasGestionnaire exportCas() {
        return new ExporterCasGestionnaire(voisins, new ExporterCasGestionnaire.Voisins(voisins, installations, valeurs),
                new ExporterCasGestionnaire.Sortie(formats, voisins, UUID::randomUUID), porteeAnalytique());
    }

    CalculerIndicateurVentileGestionnaire ventilation() {
        return new CalculerIndicateurVentileGestionnaire(calcul(), new AttributionVentilationGestionnaire(
                new AttributionCasGestionnaire(voisins, sejours), new AttributionInterventionsGestionnaire(voisins,
                new NommageChirurgiensGestionnaire(new VentilationInterventionsMemoire(interventions),
                        new ChirurgiensGestionnaire(chirurgiens, chirurgiens))), new AttributionPathogenesGestionnaire(voisins, catalogues, catalogues,
                catalogues), Map.<AxeVentilation, StrategieVentilation>of(AxeVentilation.MISSION, mission(), AxeVentilation.UNITE,
                new VentilationParUniteGestionnaire(tauxSejour(), attributionUnites(), missions), AxeVentilation.CLIENTELE,
                new VentilationParClienteleGestionnaire(tauxSejour(), attributionUnites(), missions, clienteles), AxeVentilation.TRANCHE_AGE,
                new VentilationParTrancheAgeGestionnaire(tauxSejour(), new AttributionCasGestionnaire(voisins, sejours), tranches))),
                exercices, porteeAnalytique());
    }

    TauxGlobalSejourGestionnaire tauxSejour() {
        return new TauxGlobalSejourGestionnaire(calcul());
    }

    AttributionUnitesGestionnaire attributionUnites() {
        return new AttributionUnitesGestionnaire(voisins, new OccupationUnitesMemoire(sejoursParcours));
    }

    VentilationParMissionGestionnaire mission() {
        return new VentilationParMissionGestionnaire(calcul(), porteeAnalytique(), missions, missions);
    }

    CalculerVentilationParPeriodeGestionnaire ventilationParPeriode() {
        return new CalculerVentilationParPeriodeGestionnaire(ventilation(), exercices);
    }

    DefinirExerciceGestionnaire definitionExercice() {
        return new DefinirExerciceGestionnaire(exercices, UUID::randomUUID);
    }

    ListerExercicesGestionnaire listeExercices() {
        return new ListerExercicesGestionnaire(exercices);
    }

    ListerIndicateursGestionnaire liste() {
        return new ListerIndicateursGestionnaire(memoire);
    }

    LireParametresAnalytiqueGestionnaire parametres() {
        return new LireParametresAnalytiqueGestionnaire(valeurs);
    }

    /** Cas confirmés du programme pour 1 000 patients-jours. */
    SaisieFormuleVue formule() {
        return new SaisieFormuleVue(Optional.of(programme), Set.of(confirme), Optional.of("PATIENTS_JOURS"), Optional.empty(),
                Optional.of(1000));
    }

    static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return AnalytiqueFabrique.LE;
            }

            @Override
            public LocalDate aujourdhui() {
                return AnalytiqueFabrique.LE.atZone(ZoneOffset.UTC).toLocalDate();
            }
        };
    }

    /** Portée par permission : lecture, export nominatif et ventilation par médecin réglables séparément (vide : tout le tenant). */
    static final class Portee implements PorteeUtilisateur {

        private Optional<Set<UUID>> lecture = Optional.empty();
        private Optional<Set<UUID>> nominatif = Optional.empty();
        private Optional<Set<UUID>> medecin = Optional.empty();

        void medecin(Set<UUID> installations) {
            medecin = Optional.of(Set.copyOf(installations));
        }

        void lecture(Set<UUID> installations) {
            lecture = Optional.of(Set.copyOf(installations));
        }

        void nominatif(Set<UUID> installations) {
            nominatif = Optional.of(Set.copyOf(installations));
        }

        @Override
        public Optional<Set<UUID>> installationsAutorisees(String permission) {
            return switch (permission) {
                case EXPORT_NOMINATIF -> nominatif;
                case VENTILER_MEDECIN -> medecin;
                default -> lecture;
            };
        }
    }
}
