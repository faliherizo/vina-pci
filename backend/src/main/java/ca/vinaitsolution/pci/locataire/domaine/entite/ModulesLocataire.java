package ca.vinaitsolution.pci.locataire.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;

import java.util.Objects;
import java.util.Set;

/** Modules désactivés d'un tenant (MT-10 a) ; un module absent de l'ensemble est actif. Les données du module ne sont jamais touchées. */
public record ModulesLocataire(LocataireId locataire, Set<CodeModule> inactifs) {

    public ModulesLocataire {
        Objects.requireNonNull(locataire, "locataire");
        inactifs = Set.copyOf(inactifs);
    }

    public boolean estActif(CodeModule module) {
        return !inactifs.contains(module);
    }
}
