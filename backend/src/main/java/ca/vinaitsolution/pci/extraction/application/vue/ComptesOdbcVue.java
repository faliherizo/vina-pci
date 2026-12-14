package ca.vinaitsolution.pci.extraction.application.vue;

import java.util.List;

/** Comptes ODBC actifs du tenant, avec le point d'accès commun et le plafond (ST-74). */
public record ComptesOdbcVue(List<CompteOdbcVue> comptes, PointAccesOdbcVue pointAcces, int plafond) {

    public ComptesOdbcVue {
        comptes = List.copyOf(comptes);
    }
}
