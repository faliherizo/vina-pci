package ca.vinaitsolution.pci.analytique.api.mappeur;

import ca.vinaitsolution.pci.analytique.api.dto.CourbeReponse;
import ca.vinaitsolution.pci.analytique.api.dto.FormuleDemande;
import ca.vinaitsolution.pci.analytique.api.dto.IndicateurReponse;
import ca.vinaitsolution.pci.analytique.api.dto.ParametresAnalytiqueReponse;
import ca.vinaitsolution.pci.analytique.api.dto.PointCourbeReponse;
import ca.vinaitsolution.pci.analytique.api.dto.ResultatIndicateurReponse;
import ca.vinaitsolution.pci.analytique.api.dto.ValeurAnalytiqueReponse;
import ca.vinaitsolution.pci.analytique.api.dto.VentilationReponse;
import ca.vinaitsolution.pci.analytique.application.vue.CourbeVue;
import ca.vinaitsolution.pci.analytique.application.vue.FichierExportVue;
import ca.vinaitsolution.pci.analytique.application.vue.IndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ParametresAnalytiqueVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieFormuleVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/** Vues du module analytique ⇄ DTO de l'API (ST-08) ; fichiers d'export en pièce jointe. */
public final class AnalytiqueMappeur {

    private static final Map<FormatFichier, String> TYPES = Map.of(FormatFichier.CSV, "text/csv;charset=UTF-8",
            FormatFichier.XLSX, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            FormatFichier.DOCX, "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            FormatFichier.PPTX, "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            FormatFichier.PDF, "application/pdf");

    private AnalytiqueMappeur() {
    }

    /** Formule absente : saisie vide, refusée par champ ; éléments nuls ignorés. */
    public static SaisieFormuleVue formule(FormuleDemande demande) {
        FormuleDemande saisie = Objects.requireNonNullElse(demande, new FormuleDemande(null, null, null, null, null));
        return new SaisieFormuleVue(Optional.ofNullable(saisie.programmeId()), Objects.requireNonNullElse(saisie.etats(), List.<UUID>of())
                .stream().filter(Objects::nonNull).collect(Collectors.toSet()), Optional.ofNullable(saisie.denominateur()),
                Optional.ofNullable(saisie.typeExpositionId()), Optional.ofNullable(saisie.multiplicateur()));
    }

    public static IndicateurReponse indicateur(IndicateurVue vue) {
        IndicateurVue.FormuleVue formule = vue.formule();
        return new IndicateurReponse(vue.id(), vue.code(), vue.libelles(), formule.programmeId(), formule.etats(), formule.denominateur(),
                formule.typeExpositionId().orElse(null), formule.multiplicateur(), vue.version());
    }

    public static ResultatIndicateurReponse resultat(ResultatIndicateurVue vue) {
        return new ResultatIndicateurReponse(indicateur(vue.indicateur()), vue.installationId().orElse(null), vue.debut(), vue.fin(),
                vue.calcul().numerateur(), vue.calcul().denominateur(), vue.calcul().valeur().orElse(null));
    }

    public static CourbeReponse courbe(CourbeVue vue) {
        return new CourbeReponse(vue.programmeId(), vue.granularite(), vue.points().stream()
                .map(point -> new PointCourbeReponse(point.debut(), point.cas())).toList(), vue.ventilation().stream()
                .map(ligne -> new VentilationReponse(ligne.installationId(), ligne.cas())).toList());
    }

    public static ParametresAnalytiqueReponse parametres(ParametresAnalytiqueVue vue) {
        return new ParametresAnalytiqueReponse(valeurs(vue.programmes()), valeurs(vue.etats()), valeurs(vue.typesExposition()));
    }

    /** Fichier en pièce jointe : nom sans renseignement personnel, extension du format. */
    public static ResponseEntity<byte[]> fichier(FichierExportVue fichier) {
        String nom = fichier.nom() + "." + fichier.format().name().toLowerCase(Locale.ROOT);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(TYPES.get(fichier.format())))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nom, StandardCharsets.UTF_8).build().toString())
                .body(fichier.contenu());
    }

    private static List<ValeurAnalytiqueReponse> valeurs(List<ValeurCatalogueVue> valeurs) {
        return valeurs.stream().map(valeur -> new ValeurAnalytiqueReponse(valeur.id(), valeur.code(), valeur.libelles(),
                valeur.estEnVigueur())).toList();
    }
}
