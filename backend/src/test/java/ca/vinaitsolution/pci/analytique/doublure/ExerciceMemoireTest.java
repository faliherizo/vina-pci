package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;

/** Le contrat du calendrier financier exécuté contre la doublure en mémoire. */
class ExerciceMemoireTest implements ExerciceFinancierRepositoryContrat {

    private final ExerciceMemoire memoire = new ExerciceMemoire();

    @Override
    public ExerciceFinancierRepository exercices() {
        return memoire;
    }
}
