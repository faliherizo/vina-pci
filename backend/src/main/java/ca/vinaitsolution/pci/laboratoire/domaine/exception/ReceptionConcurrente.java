package ca.vinaitsolution.pci.laboratoire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Deux messages ont créé en même temps le même résultat : le second est mis en exception, la source le renverra. */
public class ReceptionConcurrente extends ConflitMetier {

    public static final String CODE = "laboratoire.resultat.reception-concurrente";

    public ReceptionConcurrente() {
        super(CODE);
    }
}
