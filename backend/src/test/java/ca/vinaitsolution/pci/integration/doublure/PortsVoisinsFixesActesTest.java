package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.EnregistrementActes;
import ca.vinaitsolution.pci.exposition.doublure.EnregistrementActesContrat;

import java.util.UUID;

/** Contrat du port {@link EnregistrementActes} contre la doublure des ports voisins du module integration (ST-46). */
class PortsVoisinsFixesActesTest implements EnregistrementActesContrat {

    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final LocataireId voisin = new LocataireId(UUID.randomUUID());

    @Override
    public EnregistrementActes enregistrement() {
        return voisins;
    }

    @Override
    public LocataireId locataire() {
        return locataire;
    }

    @Override
    public LocataireId voisin() {
        return voisin;
    }

    @Override
    public void correspondance(LocataireId tenant, String code) {
        voisins.correspondanceActe(tenant, SOURCE, code);
    }
}
