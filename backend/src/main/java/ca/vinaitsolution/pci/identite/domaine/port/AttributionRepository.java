package ca.vinaitsolution.pci.identite.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.entite.Attribution;
import ca.vinaitsolution.pci.identite.domaine.valeur.AttributionId;

import java.util.Optional;

public interface AttributionRepository {

    /** @throws ca.vinaitsolution.pci.identite.domaine.exception.AttributionDejaExistante si le même rôle est déjà attribué avec la même portée */
    void ajouter(Attribution attribution);

    void retirer(Attribution attribution);

    Optional<Attribution> charger(LocataireId locataire, AttributionId id);
}
