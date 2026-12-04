package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.parcours.application.port.OccupationUnites;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;

/** Le contrat de l'occupation des unités exécuté contre la doublure en mémoire (ST-36 b). */
class OccupationUnitesMemoireTest implements OccupationUnitesContrat {

    private final SejourRepositoryMemoire memoire = new SejourRepositoryMemoire();

    @Override
    public SejourRepository sejours() {
        return memoire;
    }

    @Override
    public OccupationUnites occupation() {
        return new OccupationUnitesMemoire(memoire);
    }
}
