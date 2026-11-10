package ca.vinaitsolution.pci.organisation.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;

import java.util.Optional;

public interface InstallationRepository {

    /** @throws ca.vinaitsolution.pci.organisation.domaine.exception.CodeDejaUtilise si le code est pris dans le tenant */
    void ajouter(Installation installation);

    void mettreAJour(Installation installation);

    Optional<Installation> charger(LocataireId locataire, InstallationId id);
}
