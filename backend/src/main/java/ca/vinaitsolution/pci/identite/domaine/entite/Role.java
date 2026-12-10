package ca.vinaitsolution.pci.identite.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.DefinitionRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.NomRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.PermissionsRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;

import java.util.Objects;

/** Rôle défini par le tenant : un ensemble nommé de permissions définies par le logiciel (ADR 0007). */
public record Role(RoleId id, LocataireId locataire, DefinitionRole definition, PermissionsRole permissions) {

    public Role {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(definition, "definition");
        Objects.requireNonNull(permissions, "permissions");
    }

    /** Même rôle, même code, sous un nouveau nom et avec de nouvelles permissions (ST-69). */
    public Role redefinir(NomRole nom, PermissionsRole nouvelles) {
        return new Role(id, locataire, new DefinitionRole(definition.code(), nom), nouvelles);
    }
}
