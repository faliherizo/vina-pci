package ca.vinaitsolution.pci.configuration.doublure;

import ca.vinaitsolution.pci.configuration.domaine.port.FormulaireRepository;

/** Le contrat exécuté contre la doublure en mémoire. */
class FormulaireMemoireTest implements FormulaireRepositoryContrat {

    private final FormulaireMemoire memoire = new FormulaireMemoire();

    @Override
    public FormulaireRepository formulaires() {
        return memoire;
    }
}
