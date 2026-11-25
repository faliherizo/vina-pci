package ca.vinaitsolution.pci.evenement.doublure;

import ca.vinaitsolution.pci.evenement.domaine.port.AlertesComplicationRepository;

/** Le contrat exécuté contre la doublure en mémoire. */
class AlertesComplicationMemoireTest implements AlertesComplicationContrat {

    private final AlertesComplicationMemoire memoire = new AlertesComplicationMemoire();

    @Override
    public AlertesComplicationRepository alertes() {
        return memoire;
    }
}
