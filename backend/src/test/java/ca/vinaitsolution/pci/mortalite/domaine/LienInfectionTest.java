package ca.vinaitsolution.pci.mortalite.domaine;

import ca.vinaitsolution.pci.mortalite.domaine.service.LienInfection;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Diagnostic;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Lien entre le décès et les cas (H-5, CA-2, CA-3) : fenêtre de 30 jours bornes incluses, association par un cas nosocomial. */
class LienInfectionTest {

    private static final LocalDate DECES = LocalDate.parse("2026-10-31");

    @Test
    void doitRetenirLesCasDeLaFenetreBornesInclusesDuPlusRecentAuPlusAncien() {
        // Arrange
        Diagnostic premierJour = cas(LocalDate.parse("2026-10-01"), false);
        Diagnostic jourDuDeces = cas(DECES, false);
        List<Diagnostic> cas = List.of(premierJour, jourDuDeces, cas(LocalDate.parse("2026-09-30"), true), cas(DECES.plusDays(1), true));

        // Act
        List<Diagnostic> diagnostics = LienInfection.diagnostics(DECES, cas);

        // Assert
        assertThat(diagnostics).containsExactly(jourDuDeces, premierJour);
        assertThat(LienInfection.debutFenetre(DECES)).isEqualTo(LocalDate.parse("2026-10-01"));
    }

    @Test
    void doitAssocierLeDecesAUnCasNosocomialDeLaFenetreSeulement() {
        // Arrange
        List<Diagnostic> horsFenetre = List.of(cas(LocalDate.parse("2026-09-30"), true), cas(LocalDate.parse("2026-10-10"), false));

        // Act
        boolean estAssocie = LienInfection.estAssocie(DECES, List.of(cas(LocalDate.parse("2026-10-05"), true)));

        // Assert
        assertThat(estAssocie).isTrue();
        assertThat(LienInfection.estAssocie(DECES, horsFenetre)).isFalse();
    }

    @Test
    void doitDepartagerDeuxCasDuMemeJourParIdentifiant() {
        // Arrange
        Diagnostic a = new Diagnostic(UUID.fromString("00000000-0000-4000-8000-00000000000a"), UUID.randomUUID(), DECES, false);
        Diagnostic b = new Diagnostic(UUID.fromString("00000000-0000-4000-8000-00000000000b"), UUID.randomUUID(), DECES, false);

        // Act
        List<Diagnostic> diagnostics = LienInfection.diagnostics(DECES, List.of(b, a));

        // Assert
        assertThat(diagnostics).containsExactly(a, b);
    }

    private static Diagnostic cas(LocalDate debut, boolean estNosocomial) {
        return new Diagnostic(UUID.randomUUID(), UUID.randomUUID(), debut, estNosocomial);
    }
}
