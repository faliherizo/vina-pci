package ca.vinaitsolution.pci.referentiel.doublure;

import ca.vinaitsolution.pci.referentiel.domaine.port.CatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.CorrespondanceRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.ValeurCatalogueRepository;

class CataloguesMemoireTest implements CataloguesContrat {

    private final CataloguesMemoire memoire = new CataloguesMemoire();

    @Override
    public CatalogueRepository catalogues() {
        return memoire;
    }

    @Override
    public ValeurCatalogueRepository valeurs() {
        return memoire;
    }

    @Override
    public CorrespondanceRepository correspondances() {
        return memoire;
    }
}
