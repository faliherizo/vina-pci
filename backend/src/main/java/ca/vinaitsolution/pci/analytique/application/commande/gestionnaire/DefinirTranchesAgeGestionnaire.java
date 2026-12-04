package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.DefinirTranchesAgeCommande;
import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;
import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;

/** Le tenant définit ses tranches d'âge (ST-36 b, C-68) ; les bornes sont validées par le domaine, puis remplacent les précédentes. */
public class DefinirTranchesAgeGestionnaire {

    private final TranchesAgeRepository tranches;

    public DefinirTranchesAgeGestionnaire(TranchesAgeRepository tranches) {
        this.tranches = tranches;
    }

    @ModificationConfiguration(domaine = "analytique.tranches-age.definir")
    public void traiter(DefinirTranchesAgeCommande commande) {
        tranches.enregistrer(commande.locataire(), new TranchesAge(commande.bornes()));
    }
}
