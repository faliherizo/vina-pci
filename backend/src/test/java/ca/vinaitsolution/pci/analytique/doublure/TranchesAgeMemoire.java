package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Tranches d'âge en mémoire (ST-36 b) ; mêmes garanties que l'adaptateur JPA (suite de contrat). */
public final class TranchesAgeMemoire implements TranchesAgeRepository {

    private final Map<LocataireId, TranchesAge> tranches = new HashMap<>();

    @Override
    public Optional<TranchesAge> charger(LocataireId locataire) {
        return Optional.ofNullable(tranches.get(locataire));
    }

    @Override
    public void enregistrer(LocataireId locataire, TranchesAge definies) {
        tranches.put(locataire, definies);
    }
}
