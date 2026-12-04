package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.analytique.application.requete.LireTranchesAgeRequete;
import ca.vinaitsolution.pci.analytique.application.vue.TranchesAgeVue;
import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;

import java.util.List;

/** Tranches d'âge du tenant (ST-36 b) ; aucune bornes tant qu'il n'en a défini aucune. */
public class LireTranchesAgeGestionnaire {

    private final TranchesAgeRepository tranches;

    public LireTranchesAgeGestionnaire(TranchesAgeRepository tranches) {
        this.tranches = tranches;
    }

    @ReferentielBorne
    public TranchesAgeVue traiter(LireTranchesAgeRequete requete) {
        return new TranchesAgeVue(tranches.charger(requete.locataire()).map(TranchesAge::bornes).orElse(List.of()));
    }
}
