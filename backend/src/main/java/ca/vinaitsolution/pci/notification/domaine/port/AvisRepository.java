package ca.vinaitsolution.pci.notification.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.entite.Avis;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;

import java.util.Optional;

/** Avis du tenant (ST-32). */
public interface AvisRepository {

    void ajouter(Avis avis);

    Optional<Avis> trouver(LocataireId locataire, AvisId id);
}
