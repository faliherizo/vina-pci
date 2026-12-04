package ca.vinaitsolution.pci.analytique.domaine.port;

import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** Tranches d'âge définies par le tenant (ST-36 b) ; vide tant qu'il n'en a défini aucune. */
public interface TranchesAgeRepository {

    Optional<TranchesAge> charger(LocataireId locataire);

    /** Remplace les tranches du tenant. */
    void enregistrer(LocataireId locataire, TranchesAge tranches);
}
