package ca.vinaitsolution.pci.locataire.infrastructure;

import ca.vinaitsolution.pci.locataire.application.port.PrefactureLecture;
import ca.vinaitsolution.pci.locataire.application.port.TaxeLecture;
import ca.vinaitsolution.pci.locataire.domaine.port.PrefactureRepository;
import ca.vinaitsolution.pci.locataire.domaine.port.TaxeRepository;
import ca.vinaitsolution.pci.locataire.doublure.FacturationContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des taxes et des préfactures contre PostgreSQL, en portée plateforme (ADR 0021). */
class FacturationRepositoryAdaptateurTest extends IntegrationPostgres implements FacturationContrat {

    @Autowired
    private TaxeRepository taxes;

    @Autowired
    private TaxeLecture lectureTaxes;

    @Autowired
    private PrefactureRepository prefactures;

    @Autowired
    private PrefactureLecture lecturePrefactures;

    @Override
    public TaxeRepository taxes() {
        return taxes;
    }

    @Override
    public TaxeLecture lectureTaxes() {
        return lectureTaxes;
    }

    @Override
    public PrefactureRepository prefactures() {
        return prefactures;
    }

    @Override
    public PrefactureLecture lecturePrefactures() {
        return lecturePrefactures;
    }
}
