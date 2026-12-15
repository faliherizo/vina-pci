package ca.vinaitsolution.pci.extraction.application.vue;

import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;

import java.util.List;
import java.util.Set;

/** Comptes ODBC actifs du tenant, avec le point d'accès commun, le plafond (ST-74) et les modes offerts par l'installation (ST-77). */
public record ComptesOdbcVue(List<CompteOdbcVue> comptes, PointAccesOdbcVue pointAcces, int plafond, Set<ModeCompteOdbc> modesOfferts) {

    public ComptesOdbcVue {
        comptes = List.copyOf(comptes);
        modesOfferts = Set.copyOf(modesOfferts);
    }
}
