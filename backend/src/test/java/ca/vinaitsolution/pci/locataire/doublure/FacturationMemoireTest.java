package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.locataire.application.port.PrefactureLecture;
import ca.vinaitsolution.pci.locataire.application.port.TaxeLecture;
import ca.vinaitsolution.pci.locataire.domaine.port.PrefactureRepository;
import ca.vinaitsolution.pci.locataire.domaine.port.TaxeRepository;

/** Contrat des taxes et des préfactures contre les doublures. */
class FacturationMemoireTest implements FacturationContrat {

    private final TaxesMemoire taxes = new TaxesMemoire();
    private final PrefacturesMemoire prefactures = new PrefacturesMemoire();

    @Override
    public TaxeRepository taxes() {
        return taxes;
    }

    @Override
    public TaxeLecture lectureTaxes() {
        return taxes;
    }

    @Override
    public PrefactureRepository prefactures() {
        return prefactures;
    }

    @Override
    public PrefactureLecture lecturePrefactures() {
        return prefactures;
    }
}
