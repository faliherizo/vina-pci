package ca.vinaitsolution.pci.precaution.infrastructure;

import ca.vinaitsolution.pci.precaution.application.port.StatutPrecautions;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.doublure.StatutPrecautionsContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du statut « sous précautions » (ST-51) contre Spring Data JPA et PostgreSQL réel, sous RLS. */
class StatutPrecautionsAdaptateurTest extends IntegrationPostgres implements StatutPrecautionsContrat {

    @Autowired
    private PrecautionRepository precautions;

    @Autowired
    private StatutPrecautions statut;

    @Override
    public PrecautionRepository precautions() {
        return precautions;
    }

    @Override
    public StatutPrecautions statut() {
        return statut;
    }
}
