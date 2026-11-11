package ca.vinaitsolution.pci.identite.application.validator;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.identite.application.commande.AttribuerRoleCommande;
import ca.vinaitsolution.pci.identite.application.port.InstallationsDuTenant;
import ca.vinaitsolution.pci.identite.domaine.entite.Role;
import ca.vinaitsolution.pci.identite.domaine.entite.Utilisateur;
import ca.vinaitsolution.pci.identite.domaine.exception.UtilisateurIntrouvable;
import ca.vinaitsolution.pci.identite.domaine.port.RoleRepository;
import ca.vinaitsolution.pci.identite.domaine.port.UtilisateurRepository;
import ca.vinaitsolution.pci.identite.domaine.valeur.PorteeAttribution;

/**
 * Utilisateur du tenant (404), rôle du tenant (400 sur {@code roleId}), installation active du tenant (400 sur
 * {@code installationId}) — MT-07, règle 3.
 */
public class AttribuerRoleValidator {

    static final String ROLE_INCONNU = "identite.attribution.role-inconnu";
    static final String INSTALLATION_INCONNUE = "identite.attribution.installation-inconnue";

    private final UtilisateurRepository utilisateurs;
    private final RoleRepository roles;
    private final InstallationsDuTenant installations;

    public AttribuerRoleValidator(UtilisateurRepository utilisateurs, RoleRepository roles,
                                  InstallationsDuTenant installations) {
        this.utilisateurs = utilisateurs;
        this.roles = roles;
        this.installations = installations;
    }

    public AttributionValidee valider(AttribuerRoleCommande commande) {
        Utilisateur utilisateur = utilisateurs.charger(commande.locataire(), commande.utilisateur())
                .orElseThrow(UtilisateurIntrouvable::new);
        Role role = roles.charger(commande.locataire(), commande.role())
                .orElseThrow(() -> ValidationEchouee.surLeChamp("roleId", ROLE_INCONNU));
        boolean installationInconnue = commande.installation()
                .filter(id -> !installations.estActive(commande.locataire(), id.toString())).isPresent();
        if (installationInconnue) {
            throw ValidationEchouee.surLeChamp("installationId", INSTALLATION_INCONNUE);
        }
        return new AttributionValidee(utilisateur, role, new PorteeAttribution(commande.installation()));
    }

    /** Attribution valide, prête à enregistrer. */
    public record AttributionValidee(Utilisateur utilisateur, Role role, PorteeAttribution portee) {
    }
}
