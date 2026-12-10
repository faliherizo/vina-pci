package ca.vinaitsolution.pci.identite.domaine.politique;

import ca.vinaitsolution.pci.identite.domaine.exception.RoleDetenuParLeDemandeur;

/**
 * Séparation des pouvoirs (ADR 0037, ADR 0062) : un rôle est redéfini ou retiré par une personne qui ne le détient pas, sans
 * quoi un administrateur pourrait étendre ses propres droits.
 */
public final class PolitiqueRedefinitionRole {

    private PolitiqueRedefinitionRole() {
    }

    public static void verifier(boolean detenuParLeDemandeur) {
        if (detenuParLeDemandeur) {
            throw new RoleDetenuParLeDemandeur();
        }
    }
}
