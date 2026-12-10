package ca.vinaitsolution.pci.identite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Séparation des pouvoirs (ADR 0062) : nul ne redéfinit ni ne retire un rôle qu'il détient lui-même. */
public class RoleDetenuParLeDemandeur extends RegleMetierViolee {

    public static final String CODE = "identite.role.detenu-par-le-demandeur";

    public RoleDetenuParLeDemandeur() {
        super(CODE);
    }
}
