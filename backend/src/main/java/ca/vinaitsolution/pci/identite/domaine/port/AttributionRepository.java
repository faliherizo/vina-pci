package ca.vinaitsolution.pci.identite.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.entite.Attribution;
import ca.vinaitsolution.pci.identite.domaine.valeur.AttributionId;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;
import ca.vinaitsolution.pci.identite.domaine.valeur.SujetUtilisateur;

import java.util.Optional;

public interface AttributionRepository {

    /** @throws ca.vinaitsolution.pci.identite.domaine.exception.AttributionDejaExistante si le même rôle est déjà attribué avec la même portée */
    void ajouter(Attribution attribution);

    void retirer(Attribution attribution);

    Optional<Attribution> charger(LocataireId locataire, AttributionId id);

    /** Au moins une attribution désigne ce rôle, quelle que soit sa portée (ST-69). */
    boolean estAttribue(LocataireId locataire, RoleId role);

    /** L'utilisateur de ce sujet détient ce rôle, quelle que soit la portée (ADR 0062). */
    boolean estDetenuPar(LocataireId locataire, RoleId role, SujetUtilisateur sujet);
}
