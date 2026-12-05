package ca.vinaitsolution.pci.integration.domaine.port;

import ca.vinaitsolution.pci.integration.domaine.entite.Reprise;

/** Rapports des reprises du système maison (ST-47) ; ajout seul. */
public interface RepriseRepository {

    void ajouter(Reprise reprise);
}
