package ca.vinaitsolution.pci.identite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Rôle encore attribué à au moins un utilisateur : ses attributions se retirent d'abord (ST-69). */
public class RoleEncoreAttribue extends ConflitMetier {

    public static final String CODE = "identite.role.encore-attribue";

    public RoleEncoreAttribue() {
        super(CODE);
    }
}
