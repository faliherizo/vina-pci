package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementRendezVous;
import ca.vinaitsolution.pci.parcours.doublure.EnregistrementRendezVousContrat;

import java.util.UUID;

/** Contrat du port {@link EnregistrementRendezVous} contre la doublure des ports voisins du module integration (ST-51). */
class PortsVoisinsFixesRendezVousTest implements EnregistrementRendezVousContrat {

    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final LocataireId voisin = new LocataireId(UUID.randomUUID());

    @Override
    public EnregistrementRendezVous enregistrement() {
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
}
