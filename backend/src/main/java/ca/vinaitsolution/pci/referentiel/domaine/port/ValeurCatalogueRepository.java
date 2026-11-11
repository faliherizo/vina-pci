package ca.vinaitsolution.pci.referentiel.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.domaine.entite.ValeurCatalogue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.ValeurCatalogueId;

import java.util.Optional;

public interface ValeurCatalogueRepository {

    /** @throws ca.vinaitsolution.pci.referentiel.domaine.exception.CodeCatalogueDejaUtilise si le code est pris dans le catalogue */
    void ajouter(ValeurCatalogue valeur);

    void mettreAJour(ValeurCatalogue valeur);

    Optional<ValeurCatalogue> charger(LocataireId locataire, ValeurCatalogueId id);
}
