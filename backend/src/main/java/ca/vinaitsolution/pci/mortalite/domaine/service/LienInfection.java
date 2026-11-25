package ca.vinaitsolution.pci.mortalite.domaine.service;

import ca.vinaitsolution.pci.mortalite.domaine.valeur.Diagnostic;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * Lien entre un décès et les cas du patient (H-5, ADR 0034) : un cas est un diagnostic du décès s'il a débuté dans les
 * {@value #FENETRE_JOURS} jours qui précèdent (bornes incluses) ; le décès est associé à une infection nosocomiale si l'un d'eux l'est.
 */
public final class LienInfection {

    public static final int FENETRE_JOURS = 30;

    private LienInfection() {
    }

    /** Premier jour de la fenêtre d'un décès : les cas débutés avant ne sont pas des diagnostics. */
    public static LocalDate debutFenetre(LocalDate deces) {
        return deces.minusDays(FENETRE_JOURS);
    }

    /** Diagnostics du décès parmi les cas du patient, du plus récent au plus ancien. */
    public static List<Diagnostic> diagnostics(LocalDate deces, Collection<Diagnostic> cas) {
        LocalDate debut = debutFenetre(deces);
        return cas.stream().filter(diagnostic -> !diagnostic.debut().isBefore(debut) && !diagnostic.debut().isAfter(deces))
                .sorted(Comparator.comparing(Diagnostic::debut).reversed().thenComparing(diagnostic -> diagnostic.cas().toString()))
                .toList();
    }

    public static boolean estAssocie(LocalDate deces, Collection<Diagnostic> cas) {
        return diagnostics(deces, cas).stream().anyMatch(Diagnostic::estNosocomial);
    }
}
