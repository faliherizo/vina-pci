package ca.vinaitsolution.pci.soutien.domaine;

import ca.vinaitsolution.pci.soutien.domaine.politique.PolitiqueRetardBillet;
import ca.vinaitsolution.pci.soutien.domaine.service.CalculEcheances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Delai;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Echeances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Jalons;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Suivi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Échéances de l'annexe 5 (heures d'horloge, jours ouvrables à Toronto) et retard (ST-68, CA-2). */
class EcheancesTest {

    private static final ZoneId TORONTO = ZoneId.of("America/Toronto");
    private final CalculEcheances calcul = new CalculEcheances(TORONTO);

    @ParameterizedTest(name = "{0} créé le {1} : prise en charge {2}, résolution {3}")
    @CsvSource({
        "P1, 2026-12-08T15:00:00Z, 2026-12-08T19:00:00Z, 2026-12-09T15:00:00Z",
        "P2, 2026-12-11T15:00:00Z, 2026-12-14T15:00:00Z, 2026-12-15T15:00:00Z",
        "P3, 2026-12-10T15:00:00Z, 2026-12-14T15:00:00Z, 2026-12-16T15:00:00Z",
        "P4, 2026-12-12T15:00:00Z, 2026-12-18T15:00:00Z, 2026-12-25T15:00:00Z"
    })
    void doitCompterLesHeuresDHorlogeEtLesJoursOuvrables(Priorite priorite, Instant creeLe, Instant priseEnCharge,
                                                        Instant resolution) {
        // Act
        Echeances echeances = calcul.calculer(priorite, creeLe);

        // Assert
        assertThat(echeances).isEqualTo(new Echeances(priseEnCharge, resolution));
    }

    @Test
    void doitGarderLHeureLocaleAuPassageALHeureNormale() {
        // Act
        Echeances echeances = calcul.calculer(Priorite.P2, Instant.parse("2026-10-30T14:00:00Z"));

        // Assert
        assertThat(echeances.priseEnCharge()).isEqualTo(Instant.parse("2026-11-02T15:00:00Z"));
    }

    @Test
    void doitRefuserUnDelaiNonPositif() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new Delai(0, Delai.Unite.HEURES));
    }

    @ParameterizedTest(name = "{0}, pris en charge {1}, à {2} : en retard {3}")
    @CsvSource({
        "NOUVEAU, false, 2026-12-08T18:00:00Z, false",
        "NOUVEAU, false, 2026-12-08T20:00:00Z, true",
        "PRIS_EN_CHARGE, true, 2026-12-08T20:00:00Z, false",
        "PRIS_EN_CHARGE, true, 2026-12-09T16:00:00Z, true",
        "RESOLU, true, 2026-12-20T16:00:00Z, false"
    })
    void doitEvaluerLeRetardSelonLEtapeEnCours(StatutBillet statut, boolean prisEnCharge, Instant maintenant, boolean attendu) {
        // Arrange
        Suivi suivi = suivi(statut, prisEnCharge);

        // Act
        boolean enRetard = PolitiqueRetardBillet.estEnRetard(suivi, maintenant);

        // Assert
        assertThat(enRetard).isEqualTo(attendu);
    }

    @Test
    void doitPrendreLEcheanceDeResolutionUneFoisLeBilletPrisEnCharge() {
        // Arrange
        Suivi nouveau = suivi(StatutBillet.NOUVEAU, false);
        Suivi pris = suivi(StatutBillet.PRIS_EN_CHARGE, true);

        // Act
        Instant courante = PolitiqueRetardBillet.echeanceCourante(pris);

        // Assert
        assertThat(courante).isEqualTo(Instant.parse("2026-12-09T15:00:00Z"));
        assertThat(PolitiqueRetardBillet.echeanceCourante(nouveau)).isEqualTo(Instant.parse("2026-12-08T19:00:00Z"));
    }

    private static Suivi suivi(StatutBillet statut, boolean prisEnCharge) {
        Optional<Instant> le = prisEnCharge ? Optional.of(Instant.parse("2026-12-08T16:00:00Z")) : Optional.empty();
        return new Suivi(Priorite.P1, new Echeances(Instant.parse("2026-12-08T19:00:00Z"), Instant.parse("2026-12-09T15:00:00Z")),
                statut, new Jalons(le, Optional.empty()));
    }
}
