package ca.vinaitsolution.pci.parcours.domaine;

import ca.vinaitsolution.pci.parcours.domaine.service.Occupation;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Occupation des unités par un séjour (ST-36 b) : unité au jour d'un cas, patients-jours par unité, présence par présence. */
class OccupationTest {

    private static final UniteRef URGENCE = new UniteRef(UUID.randomUUID());
    private static final UniteRef MEDECINE = new UniteRef(UUID.randomUUID());
    private static final UniteRef CHIRURGIE = new UniteRef(UUID.randomUUID());
    private static final LocalDate MARS = LocalDate.parse("2026-03-01");
    private static final LocalDate AVRIL = LocalDate.parse("2026-04-01");

    private static Mouvement mouvement(UniteRef unite, String debut, NatureMouvement nature) {
        return new Mouvement(unite, LocalDateTime.parse(debut), nature);
    }

    /** Urgence le 10 mars, médecine le 12, transfert annulé en chirurgie le 14, sortie le 20. */
    private static List<Mouvement> sejour() {
        return List.of(mouvement(URGENCE, "2026-03-10T09:00", NatureMouvement.ADMISSION),
                mouvement(MEDECINE, "2026-03-12T14:00", NatureMouvement.TRANSFERT),
                mouvement(CHIRURGIE, "2026-03-14T08:00", NatureMouvement.TRANSFERT).annule(LocalDateTime.parse("2026-03-14T09:00")),
                mouvement(MEDECINE, "2026-03-20T10:00", NatureMouvement.SORTIE));
    }

    @Test
    void doitRendreLaDernierePresenceCommenceeAuPlusTardCeJour() {
        // Act
        Optional<UniteRef> unite = Occupation.uniteLe(sejour(), LocalDate.parse("2026-03-15"));

        // Assert
        assertThat(unite).contains(MEDECINE);
        assertThat(Occupation.uniteLe(sejour(), LocalDate.parse("2026-03-11"))).contains(URGENCE);
        assertThat(Occupation.uniteLe(sejour(), LocalDate.parse("2026-03-12"))).contains(MEDECINE);
    }

    @Test
    void doitRendreLUniteDAdmissionAvantLAdmissionEtLaDerniereApresLaSortie() {
        // Act
        Optional<UniteRef> avant = Occupation.uniteLe(sejour(), LocalDate.parse("2026-03-01"));

        // Assert
        assertThat(avant).contains(URGENCE);
        assertThat(Occupation.uniteLe(sejour(), LocalDate.parse("2026-04-30"))).contains(MEDECINE);
    }

    @Test
    void doitIgnorerLUniteDeLaSortieQuiNEstPasUnePresence() {
        // Arrange
        List<Mouvement> sortiAilleurs = List.of(mouvement(URGENCE, "2026-03-10T09:00", NatureMouvement.ADMISSION),
                mouvement(CHIRURGIE, "2026-03-20T10:00", NatureMouvement.SORTIE));

        // Act
        Optional<UniteRef> unite = Occupation.uniteLe(sortiAilleurs, LocalDate.parse("2026-04-30"));

        // Assert
        assertThat(unite).contains(URGENCE);
    }

    @Test
    void doitNeRendreAucuneUniteSansPresenceEffective() {
        // Arrange
        List<Mouvement> annules = List.of(mouvement(URGENCE, "2026-03-10T09:00", NatureMouvement.TRANSFERT)
                .annule(LocalDateTime.parse("2026-03-10T10:00")));

        // Act
        Optional<UniteRef> unite = Occupation.uniteLe(annules, LocalDate.parse("2026-03-11"));

        // Assert
        assertThat(unite).isEmpty();
    }

    @Test
    void doitCompterLesJoursDeChaquePresenceSansLeJourDeFin() {
        // Act
        Map<UniteRef, Long> jours = Occupation.joursParUnite(sejour(), MARS, AVRIL);

        // Assert
        assertThat(jours).containsOnly(Map.entry(URGENCE, 2L), Map.entry(MEDECINE, 8L));
    }

    @Test
    void doitBornerLesJoursALaPeriodeEtOmettreUneUniteSansJour() {
        // Act
        Map<UniteRef, Long> jours = Occupation.joursParUnite(sejour(), LocalDate.parse("2026-03-13"), LocalDate.parse("2026-03-16"));

        // Assert
        assertThat(jours).containsOnly(Map.entry(MEDECINE, 3L));
    }

    @Test
    void doitCompterUnePresenceEnCoursJusquALaFinDeLaPeriode() {
        // Arrange
        List<Mouvement> enCours = List.of(mouvement(URGENCE, "2026-03-30T22:00", NatureMouvement.ADMISSION));

        // Act
        Map<UniteRef, Long> jours = Occupation.joursParUnite(enCours, MARS, AVRIL);

        // Assert
        assertThat(jours).containsOnly(Map.entry(URGENCE, 2L));
    }

    @Test
    void doitCompterLeJourDUnTransfertPourLUniteDArrivee() {
        // Arrange
        List<Mouvement> memeJour = List.of(mouvement(URGENCE, "2026-03-10T01:00", NatureMouvement.ADMISSION),
                mouvement(MEDECINE, "2026-03-10T23:00", NatureMouvement.TRANSFERT),
                mouvement(MEDECINE, "2026-03-11T10:00", NatureMouvement.SORTIE));

        // Act
        Map<UniteRef, Long> jours = Occupation.joursParUnite(memeJour, MARS, AVRIL);

        // Assert
        assertThat(jours).containsOnly(Map.entry(MEDECINE, 1L));
    }
}
