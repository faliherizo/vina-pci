package ca.vinaitsolution.pci.configuration.doublure;

import ca.vinaitsolution.pci.configuration.domaine.port.TableauDeBordRepository;

/** Le contrat exécuté contre la doublure en mémoire. */
class TableauDeBordMemoireTest implements TableauDeBordRepositoryContrat {

    private final TableauDeBordMemoire memoire = new TableauDeBordMemoire();

    @Override
    public TableauDeBordRepository tableaux() {
        return memoire;
    }
}
