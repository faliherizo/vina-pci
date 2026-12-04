package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionUnitesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.port.StrategieVentilation;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.domaine.service.VentilationTaux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;
import ca.vinaitsolution.pci.analytique.domaine.valeur.LigneVentilee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Taux ventilé par unité de soins (ST-36 b, C-68, Q-76) : chaque cas compte dans l'unité occupée par son séjour le jour de son début,
 * rapporté aux patients-jours passés dans cette unité sur la période. Lignes nommées par le code et le nom de l'unité (organisation) ;
 * une unité inconnue de l'installation garde son identifiant pour code.
 */
public class VentilationParUniteGestionnaire implements StrategieVentilation {

    private final TauxGlobalSejourGestionnaire taux;
    private final AttributionUnitesGestionnaire attribution;
    private final InstallationLecture installations;

    public VentilationParUniteGestionnaire(TauxGlobalSejourGestionnaire taux, AttributionUnitesGestionnaire attribution,
                                           InstallationLecture installations) {
        this.taux = taux;
        this.attribution = attribution;
        this.installations = installations;
    }

    @Override
    public Optional<ResultatVentileVue> ventiler(CalculerIndicateurVentileRequete requete) {
        LocataireId locataire = requete.calcul().locataire();
        return taux.traiter(requete.calcul()).map(global -> {
            AttributionUnitesGestionnaire.Repartition repartition = attribution.repartir(locataire, global.indicateur().formule(),
                    TauxGlobalSejourGestionnaire.periode(global));
            Map<String, UniteVue> unites = TauxGlobalSejourGestionnaire.unites(installations, locataire, global).stream().collect(Collectors.toMap(unite -> unite.id().toString(), Function.identity()));
            return new ResultatVentileVue(global, AxeVentilation.UNITE.name(), VentilationTaux.ventiler(texte(repartition.numerateurs()),
                    texte(repartition.denominateurs()), global.indicateur().formule().multiplicateur()).stream()
                    .map(ligne -> ligne(Optional.ofNullable(unites.get(ligne.cle())), ligne)).toList(), repartition.nonAttribues());
        });
    }

    private static Map<String, Long> texte(Map<UUID, Long> parUnite) {
        return parUnite.entrySet().stream().collect(Collectors.toMap(entree -> entree.getKey().toString(), Map.Entry::getValue));
    }

    private static LigneVentileeVue ligne(Optional<UniteVue> unite, LigneVentilee ligne) {
        return new LigneVentileeVue(new LigneVentileeVue.Valeur(ligne.cle(), unite.map(UniteVue::code).orElse(ligne.cle()),
                unite.map(UniteVue::nom), Map.of(), Optional.empty()), new ResultatIndicateurVue.Calcul(ligne.taux().numerateur(),
                ligne.taux().denominateur(), ligne.taux().valeur()));
    }
}
