package ca.vinaitsolution.pci.commun.infrastructure.sgbd;

import java.util.List;

/**
 * Isolement lu dans le catalogue du moteur avec le rôle applicatif lui-même (MT-09 c, règle 2) : ce que la base applique réellement,
 * non ce que la documentation affirme. Une implémentation par dialecte (ADR 0039, ST-70 c), choisie par {@code pci.sgbd.moteur}.
 */
public interface CatalogueIsolement {

    /** Plafond de tables lues : le schéma en compte une centaine. */
    int MAXIMUM = 500;

    /**
     * Table portant {@code locataire_id} : filtrage actif, imposé aux écritures comme au propriétaire ({@code forcee}), politique
     * présente, suppression permise au rôle applicatif.
     */
    record Table(String nom, boolean active, boolean forcee, boolean politique, boolean suppression) {
    }

    List<Table> tables();

    /** Vrai si le rôle applicatif peut contourner ou désactiver le filtrage par tenant. */
    boolean roleContourne();
}
