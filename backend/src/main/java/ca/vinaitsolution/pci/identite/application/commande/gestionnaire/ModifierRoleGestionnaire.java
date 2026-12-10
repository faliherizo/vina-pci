package ca.vinaitsolution.pci.identite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.identite.application.commande.ModifierRoleCommande;
import ca.vinaitsolution.pci.identite.application.validator.ModifierRoleValidator;
import ca.vinaitsolution.pci.identite.domaine.port.RoleRepository;

/** Redéfinit un rôle du tenant (ST-69) : effet à la requête suivante de chaque détenteur (résolution à chaque requête). */
public class ModifierRoleGestionnaire {

    private final ModifierRoleValidator validator;
    private final RoleRepository roles;

    public ModifierRoleGestionnaire(ModifierRoleValidator validator, RoleRepository roles) {
        this.validator = validator;
        this.roles = roles;
    }

    @ModificationConfiguration(domaine = "identite.role.modifier", objet = "role")
    public void traiter(ModifierRoleCommande commande) {
        roles.mettreAJour(validator.valider(commande));
    }
}
