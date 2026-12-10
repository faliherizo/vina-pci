package ca.vinaitsolution.pci.identite.application.validator;

import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.identite.application.commande.ModifierRoleCommande;
import ca.vinaitsolution.pci.identite.application.port.PermissionsConnues;
import ca.vinaitsolution.pci.identite.domaine.entite.Role;
import ca.vinaitsolution.pci.identite.domaine.exception.RoleIntrouvable;
import ca.vinaitsolution.pci.identite.domaine.politique.PolitiqueRedefinitionRole;
import ca.vinaitsolution.pci.identite.domaine.port.AttributionRepository;
import ca.vinaitsolution.pci.identite.domaine.port.RoleRepository;
import ca.vinaitsolution.pci.identite.domaine.valeur.NomRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.PermissionsRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.SujetUtilisateur;

import java.util.Optional;

/**
 * Rôle du tenant (404), redéfini par une personne qui ne le détient pas (422, ADR 0062), puis les mêmes règles de champ que la
 * création (MT-07, CA-6), toutes les erreurs en une fois.
 */
public class ModifierRoleValidator {

    private final PermissionsConnues permissions;
    private final RoleRepository roles;
    private final AttributionRepository attributions;

    public ModifierRoleValidator(PermissionsConnues permissions, RoleRepository roles, AttributionRepository attributions) {
        this.permissions = permissions;
        this.roles = roles;
        this.attributions = attributions;
    }

    /** Le rôle redéfini, prêt à enregistrer. */
    public Role valider(ModifierRoleCommande commande) {
        Role role = roles.charger(commande.locataire(), commande.role()).orElseThrow(RoleIntrouvable::new);
        PolitiqueRedefinitionRole.verifier(attributions.estDetenuPar(commande.locataire(), commande.role(),
                new SujetUtilisateur(commande.demandeur().sujet())));
        ErreursValidation erreurs = new ErreursValidation();
        Optional<NomRole> nom = ChampsRoleValidator.nom(erreurs, commande.nom());
        Optional<PermissionsRole> accordees = ChampsRoleValidator.permissions(erreurs, commande.permissions(), permissions);
        erreurs.verifier();
        return role.redefinir(nom.orElseThrow(), accordees.orElseThrow());
    }
}
