package ca.vinaitsolution.pci.analytique.api.mappeur;

import ca.vinaitsolution.pci.analytique.api.dto.ExerciceDemande;
import ca.vinaitsolution.pci.analytique.api.dto.ExerciceReponse;
import ca.vinaitsolution.pci.analytique.api.dto.LigneVentileeReponse;
import ca.vinaitsolution.pci.analytique.api.dto.PeriodeFinanciereReponse;
import ca.vinaitsolution.pci.analytique.api.dto.ResultatVentileReponse;
import ca.vinaitsolution.pci.analytique.api.dto.VentilationParPeriodeReponse;
import ca.vinaitsolution.pci.analytique.application.commande.DefinirExerciceCommande;
import ca.vinaitsolution.pci.analytique.application.vue.ExerciceVue;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.PeriodeFinanciereVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.application.vue.VentilationParPeriodeVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;
import java.util.Optional;

/** Taux ventilés, croisés avec les périodes (ST-27), et calendrier financier ⇄ DTO (ST-16 b). */
public final class VentilationMappeur {

    private VentilationMappeur() {
    }

    public static ResultatVentileReponse resultat(ResultatVentileVue vue) {
        return new ResultatVentileReponse(AnalytiqueMappeur.resultat(vue.global()), vue.axe(),
                vue.lignes().stream().map(VentilationMappeur::ligne).toList(), vue.nonAttribues());
    }

    public static VentilationParPeriodeReponse parPeriode(VentilationParPeriodeVue vue) {
        return new VentilationParPeriodeReponse(resultat(vue.exercice()), vue.periodes().stream()
                .map(colonne -> new VentilationParPeriodeReponse.Colonne(periode(colonne.periode()), resultat(colonne.ventilation())))
                .toList());
    }

    private static LigneVentileeReponse ligne(LigneVentileeVue ligne) {
        LigneVentileeVue.Valeur valeur = ligne.valeur();
        return new LigneVentileeReponse(valeur.cle(), valeur.code(), valeur.nom().orElse(null), valeur.libelles(),
                valeur.periode().map(VentilationMappeur::periode).orElse(null), ligne.calcul().numerateur(), ligne.calcul().denominateur(),
                ligne.calcul().valeur().orElse(null));
    }

    public static PeriodeFinanciereReponse periode(PeriodeFinanciereVue vue) {
        return new PeriodeFinanciereReponse(vue.numero(), vue.debut(), vue.fin());
    }

    public static ExerciceReponse exercice(ExerciceVue vue) {
        return new ExerciceReponse(vue.id(), vue.nom(), vue.periodes().stream().map(VentilationMappeur::periode).toList());
    }

    public static DefinirExerciceCommande commande(LocataireId locataire, ExerciceDemande demande) {
        List<DefinirExerciceCommande.PeriodeSaisie> periodes = Optional.ofNullable(demande.periodes()).orElse(List.of()).stream()
                .map(periode -> periode == null ? new DefinirExerciceCommande.PeriodeSaisie(Optional.empty(), Optional.empty())
                        : new DefinirExerciceCommande.PeriodeSaisie(Optional.ofNullable(periode.debut()), Optional.ofNullable(periode.fin())))
                .toList();
        return new DefinirExerciceCommande(locataire, Optional.ofNullable(demande.nom()), periodes);
    }
}
