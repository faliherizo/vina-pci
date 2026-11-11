package ca.vinaitsolution.pci.locataire.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;

import java.util.Optional;

public interface LocataireRepository {

    /** @throws ca.vinaitsolution.pci.locataire.domaine.exception.CodeLocataireDejaUtilise si le code est déjà inscrit */
    void ajouter(Locataire locataire);

    void mettreAJour(Locataire locataire);

    Optional<Locataire> charger(LocataireId id);
}
