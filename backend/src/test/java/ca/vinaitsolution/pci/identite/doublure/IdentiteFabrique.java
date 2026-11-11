package ca.vinaitsolution.pci.identite.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.entite.Role;
import ca.vinaitsolution.pci.identite.domaine.entite.Utilisateur;
import ca.vinaitsolution.pci.identite.domaine.valeur.CodeRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.DefinitionRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.IdentiteUtilisateur;
import ca.vinaitsolution.pci.identite.domaine.valeur.NomAffiche;
import ca.vinaitsolution.pci.identite.domaine.valeur.NomRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.PermissionsRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;
import ca.vinaitsolution.pci.identite.domaine.valeur.SujetUtilisateur;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

import java.util.Set;
import java.util.UUID;

public final class IdentiteFabrique {

    private IdentiteFabrique() {
    }

    public static Role role(LocataireId locataire, String code, String... permissions) {
        return new Role(new RoleId(UUID.randomUUID()), locataire,
                new DefinitionRole(new CodeRole(code), new NomRole("Rôle " + code)), new PermissionsRole(Set.of(permissions)));
    }

    public static Utilisateur utilisateur(LocataireId locataire, String sujet) {
        return Utilisateur.inscrire(new UtilisateurId(UUID.randomUUID()), locataire,
                new IdentiteUtilisateur(new SujetUtilisateur(sujet), new NomAffiche("Jeanne Tremblay")));
    }
}
