package ca.vinaitsolution.pci.identite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.identite.application.commande.CreerRoleCommande;
import ca.vinaitsolution.pci.identite.application.validator.CreerRoleValidator;
import ca.vinaitsolution.pci.identite.domaine.entite.Role;
import ca.vinaitsolution.pci.identite.domaine.port.RoleRepository;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;

/** Crée un rôle du tenant (MT-07, CA-6) ; l'unicité du code est garantie par la base. */
public class CreerRoleGestionnaire {

    private final CreerRoleValidator validator;
    private final RoleRepository roles;
    private final GenerateurIdentifiant generateur;

    public CreerRoleGestionnaire(CreerRoleValidator validator, RoleRepository roles, GenerateurIdentifiant generateur) {
        this.validator = validator;
        this.roles = roles;
        this.generateur = generateur;
    }

    @ModificationConfiguration(domaine = "identite.role.creer")
    public RoleId traiter(CreerRoleCommande commande) {
        CreerRoleValidator.RoleValidee valide = validator.valider(commande);
        Role role = new Role(new RoleId(generateur.nouveau()), commande.locataire(), valide.definition(),
                valide.permissions());
        roles.ajouter(role);
        return role.id();
    }
}
