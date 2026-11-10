package ca.vinaitsolution.pci.organisation.domaine.port;

import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;

public interface UniteRepository {

    /** @throws ca.vinaitsolution.pci.organisation.domaine.exception.CodeDejaUtilise si le code est pris dans l'installation */
    void ajouter(Unite unite);
}
