package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.analytique.application.commande.ExporterCasCommande;
import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.vue.DemandeExportCasVue;
import ca.vinaitsolution.pci.analytique.application.vue.FichierExportVue;
import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.evenement.ExportNominatifProduit;
import ca.vinaitsolution.pci.analytique.domaine.service.Pseudonymes;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Periode;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.patient.application.port.IdentitesPatients;
import ca.vinaitsolution.pci.patient.application.vue.IdentiteVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Exporte la liste des cas d'un programme (ST-08, CA-2, CA-3) : dé-identifiée par défaut (pseudonyme propre à l'export) ;
 * nominative seulement avec la permission et un motif, après consignation de chaque patient au journal de consultation.
 * Au plus {@value #BORNE} cas.
 */
public class ExporterCasGestionnaire {

    public static final int BORNE = 1000;
    static final String PROGRAMME_REQUIS = "analytique.export.programme-requis";
    static final String MOTIF_REQUIS = "analytique.export.motif-requis";
    static final String TITRE = "analytique.export.titre.cas";
    static final List<String> ENTETES = List.of("analytique.export.colonne.debut", "analytique.export.colonne.installation",
            "analytique.export.colonne.etat", "analytique.export.colonne.patient");
    static final List<String> ENTETES_NOMINATIFS = List.of("analytique.export.colonne.debut", "analytique.export.colonne.installation",
            "analytique.export.colonne.etat", "analytique.export.colonne.nom", "analytique.export.colonne.prenom",
            "analytique.export.colonne.naissance");

    private final StatistiquesCas statistiques;
    private final Voisins voisins;
    private final Sortie sortie;
    private final PorteeAnalytiqueGestionnaire portee;

    /** Ports publiés des modules voisins : identités des patients, installations, valeurs des catalogues. */
    public record Voisins(IdentitesPatients identites, RepertoireInstallations installations, ValeursAnalytiqueGestionnaire valeurs) {
    }

    /** Formats d'export, publication de l'événement de journalisation, identifiants. */
    public record Sortie(CatalogueFormatsGestionnaire formats, PublicateurEvenements publicateur, GenerateurIdentifiant generateur) {
    }

    public ExporterCasGestionnaire(StatistiquesCas statistiques, Voisins voisins, Sortie sortie, PorteeAnalytiqueGestionnaire portee) {
        this.statistiques = statistiques;
        this.voisins = voisins;
        this.sortie = sortie;
        this.portee = portee;
    }

    public FichierExportVue traiter(ExporterCasCommande commande) {
        LocataireId locataire = commande.locataire();
        DemandeExportCasVue demande = commande.demande();
        UUID programme = demande.programme().orElseThrow(() -> ValidationEchouee.surLeChamp("programmeId", PROGRAMME_REQUIS));
        Periode periode = Periode.saisie(demande.debut(), demande.fin());
        FormatExport format = sortie.formats().format(demande.format());
        boolean estNominatif = demande.estNominatif() && portee.permetNominatif(demande.installation());
        Optional<String> motif = demande.motif().map(String::strip).filter(texte -> !texte.isEmpty() && texte.length() <= 500);
        if (estNominatif && motif.isEmpty()) {
            throw ValidationEchouee.surLeChamp("motif", MOTIF_REQUIS);
        }
        Optional<Set<UUID>> perimetre = portee.perimetre(demande.installation());
        List<CasListeVue> cas = perimetre.filter(Set::isEmpty).isPresent() ? List.of()
                : statistiques.liste(locataire, new FiltreStatistiquesVue(programme, perimetre, periode.debut(), periode.fin()), BORNE);
        UUID export = sortie.generateur().nouveau();
        TableauExportVue tableau = estNominatif ? nominatif(commande, export, cas, motif.orElseThrow())
                : new TableauExportVue(TITRE, ENTETES, lignes(locataire, cas, ligne -> List.of(Pseudonymes.de(export, ligne.patientId()))));
        return new FichierExportVue("cas-" + periode.debut() + "_" + periode.fin(), format.format(), format.produire(tableau));
    }

    private TableauExportVue nominatif(ExporterCasCommande commande, UUID export, List<CasListeVue> cas, String motif) {
        LocataireId locataire = commande.locataire();
        Set<UUID> patients = cas.stream().map(CasListeVue::patientId).collect(Collectors.toSet());
        sortie.publicateur().publier(new ExportNominatifProduit(locataire, commande.auteur().sujet(), export,
                patients.stream().sorted().toList(), motif));
        Map<UUID, IdentiteVue> identites = voisins.identites().identites(locataire, patients.stream().map(UUID::toString)
                .collect(Collectors.toSet())).stream().collect(Collectors.toMap(IdentiteVue::id, Function.identity()));
        return new TableauExportVue(TITRE, ENTETES_NOMINATIFS, lignes(locataire, cas, ligne -> Optional.ofNullable(
                identites.get(ligne.patientId())).map(identite -> List.of(identite.nom(), identite.prenom(),
                identite.dateNaissance().toString())).orElse(List.of("", "", ""))));
    }

    private List<List<String>> lignes(LocataireId locataire, List<CasListeVue> cas, Function<CasListeVue, List<String>> patient) {
        Map<UUID, String> etats = voisins.valeurs().etats(locataire).stream()
                .collect(Collectors.toMap(ValeurCatalogueVue::id, ValeurCatalogueVue::code));
        Map<UUID, String> installations = cas.stream().flatMap(ligne -> ligne.installationId().stream()).distinct()
                .collect(Collectors.toMap(Function.identity(), id -> voisins.installations().installation(locataire, id.toString())
                        .map(InstallationVue::code).orElse(id.toString())));
        return cas.stream().map(ligne -> {
            List<String> colonnes = new ArrayList<>(List.of(ligne.debut().toString(),
                    ligne.installationId().map(installations::get).orElse(""), ligne.etatId().map(id -> etats.getOrDefault(id,
                            id.toString())).orElse("")));
            colonnes.addAll(patient.apply(ligne));
            return List.copyOf(colonnes);
        }).toList();
    }
}
