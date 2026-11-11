package ca.vinaitsolution.pci.identite.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.entite.Role;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;

import java.util.Optional;

public interface RoleRepository {

    /** @throws ca.vinaitsolution.pci.identite.domaine.exception.CodeRoleDejaUtilise si le code est pris dans le tenant */
    void ajouter(Role role);

    Optional<Role> charger(LocataireId locataire, RoleId id);
}
