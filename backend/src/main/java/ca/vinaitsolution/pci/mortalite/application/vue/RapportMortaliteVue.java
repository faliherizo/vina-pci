package ca.vinaitsolution.pci.mortalite.application.vue;

import ca.vinaitsolution.pci.commun.application.pagination.Page;

/** Rapport de mortalité (A.4.6, A.4.8) : totaux sur toute la période et lignes paginées, les plus récentes d'abord. */
public record RapportMortaliteVue(Totaux totaux, Page<LigneMortaliteVue> lignes) {

    /** Décès, décès associés à une infection nosocomiale (H-5) et décès déclarés attribuables (H-3). */
    public record Totaux(long deces, long associes, long attribuables) {
    }
}
