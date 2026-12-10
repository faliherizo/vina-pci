package ca.vinaitsolution.pci.identite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.identite.application.commande.RetirerRoleCommande;
import ca.vinaitsolution.pci.identite.domaine.entite.Role;
import ca.vinaitsolution.pci.identite.domaine.exception.RoleEncoreAttribue;
import ca.vinaitsolution.pci.identite.domaine.exception.RoleIntrouvable;
import ca.vinaitsolution.pci.identite.domaine.port.AttributionRepository;
import ca.vinaitsolution.pci.identite.domaine.port.RoleRepository;

/**
 * Retire un rôle que plus personne ne détient (ST-69) ; un rôle encore attribué est refusé (409), ses attributions se retirent
 * d'abord. Personne ne le détenant, la séparation des pouvoirs (ADR 0062) est acquise.
 */
public class RetirerRoleGestionnaire {

    private final RoleRepository roles;
    private final AttributionRepository attributions;

    public RetirerRoleGestionnaire(RoleRepository roles, AttributionRepository attributions) {
        this.roles = roles;
        this.attributions = attributions;
    }

    @ModificationConfiguration(domaine = "identite.role.retirer", objet = "role")
    public void traiter(RetirerRoleCommande commande) {
        Role role = roles.charger(commande.locataire(), commande.role()).orElseThrow(RoleIntrouvable::new);
        if (attributions.estAttribue(commande.locataire(), commande.role())) {
            throw new RoleEncoreAttribue();
        }
        roles.retirer(role);
    }
}
