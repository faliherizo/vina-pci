package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;

/** Le contrat du dépôt exécuté contre la doublure en mémoire. */
class IndicateurMemoireTest implements IndicateurRepositoryContrat {

    private final IndicateurMemoire memoire = new IndicateurMemoire();

    @Override
    public IndicateurRepository indicateurs() {
        return memoire;
    }
}
