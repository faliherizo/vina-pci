package ca.vinaitsolution.pci.portabilite.domaine.port;

import ca.vinaitsolution.pci.portabilite.domaine.entite.DemandeExport;

/** Registre des exports complets, en ajout seul. */
public interface RegistreExportsRepository {

    void consigner(DemandeExport demande);
}
