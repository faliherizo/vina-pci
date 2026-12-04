package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;

import java.util.List;
import java.util.Optional;

/**
 * Préambule des axes de séjour autonomes (ST-36 b : unité, clientèle, tranche d'âge) : une installation est exigée, le taux global est
 * celui de ST-08 et son dénominateur doit être les patients-jours (seuls les séjours portent une unité ou un âge) ; vide : indicateur
 * inconnu (404).
 */
public class TauxGlobalSejourGestionnaire {

    private static final String PATIENTS_JOURS = new Denominateur.PatientsJours().nom();

    private final CalculerIndicateurGestionnaire calcul;

    public TauxGlobalSejourGestionnaire(CalculerIndicateurGestionnaire calcul) {
        this.calcul = calcul;
    }

    public Optional<ResultatIndicateurVue> traiter(CalculerIndicateurRequete base) {
        base.installation().orElseThrow(() -> ValidationEchouee.surLeChamp("installationId",
                CalculerIndicateurGestionnaire.INSTALLATION_REQUISE));
        Optional<ResultatIndicateurVue> global = calcul.traiter(base);
        if (global.filter(resultat -> !PATIENTS_JOURS.equals(resultat.indicateur().formule().denominateur())).isPresent()) {
            throw new VentilationImpossible(VentilationImpossible.DENOMINATEUR);
        }
        return global;
    }

    /** Installation et période du taux global, pour les ports du parcours. */
    static PeriodePresenceVue periode(ResultatIndicateurVue global) {
        return new PeriodePresenceVue(global.installationId().orElseThrow(), global.debut(), global.fin());
    }

    /** Unités de l'installation du taux global, lue parmi les installations publiées du tenant (aucune si elle n'y figure pas). */
    static List<UniteVue> unites(InstallationLecture installations, LocataireId locataire, ResultatIndicateurVue global) {
        return installations.lister(locataire, global.fin()).stream()
                .filter(installation -> global.installationId().filter(installation.id()::equals).isPresent())
                .flatMap(installation -> installations.unites(locataire, installation).stream()).toList();
    }
}
