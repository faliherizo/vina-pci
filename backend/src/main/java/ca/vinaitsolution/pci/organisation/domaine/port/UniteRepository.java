package ca.vinaitsolution.pci.organisation.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;

import java.util.Optional;

public interface UniteRepository {

    /** @throws ca.vinaitsolution.pci.organisation.domaine.exception.CodeDejaUtilise si le code est pris dans l'installation */
    void ajouter(Unite unite);

    /** L'unité de cette installation du tenant (ST-36 b) ; vide : inconnue, d'une autre installation ou d'un autre tenant. */
    Optional<Unite> charger(LocataireId locataire, InstallationId installation, UniteId unite);

    /** Enregistre la clientèle de l'unité (ST-36 b) ; seule donnée modifiable d'une unité. */
    void mettreAJour(Unite unite);
}
