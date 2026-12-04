package ca.vinaitsolution.pci.analytique.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;

/** Bornes inférieures des tranches d'âge saisies par le tenant (ST-36 b), en années révolues. */
public record DefinirTranchesAgeCommande(LocataireId locataire, List<Integer> bornes) {

    public DefinirTranchesAgeCommande {
        bornes = List.copyOf(bornes);
    }
}
