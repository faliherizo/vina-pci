package ca.vinaitsolution.pci.parcours.domaine;

import ca.vinaitsolution.pci.parcours.domaine.service.CoPresence;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Co-présence dans une unité (ST-17) : intervalles reconstitués des mouvements effectifs, bornés à la période, puis communs. */
class CoPresenceTest {

    private static final UniteRef URGENCE = new UniteRef(UUID.randomUUID());
    private static final UniteRef MEDECINE = new UniteRef(UUID.randomUUID());
    private static final UniteRef CHIRURGIE = new UniteRef(UUID.randomUUID());
    private static final LocalDateTime DEBUT = LocalDateTime.parse("2026-03-10T00:00");
    private static final LocalDateTime FIN = LocalDateTime.parse("2026-03-20T00:00");

    private static Mouvement mouvement(UniteRef unite, String debut, NatureMouvement nature) {
        return new Mouvement(unite, LocalDateTime.parse(debut), nature);
    }

    private static CoPresence.Intervalle intervalle(UniteRef unite, String debut, String fin) {
        return new CoPresence.Intervalle(unite, LocalDateTime.parse(debut), LocalDateTime.parse(fin));
    }

    @Test
    void doitFaireCourirChaquePresenceJusquAuMouvementEffectifSuivantEtIgnorerLaSortie() {
        // Arrange
        List<Mouvement> mouvements = List.of(mouvement(URGENCE, "2026-03-11T09:00", NatureMouvement.ADMISSION),
                mouvement(CHIRURGIE, "2026-03-12T08:00", NatureMouvement.TRANSFERT).annule(LocalDateTime.parse("2026-03-12T09:00")),
                mouvement(MEDECINE, "2026-03-13T14:00", NatureMouvement.TRANSFERT),
                mouvement(MEDECINE, "2026-03-15T10:00", NatureMouvement.SORTIE));

        // Act
        List<CoPresence.Intervalle> intervalles = CoPresence.intervalles(mouvements, DEBUT, FIN);

        // Assert
        assertThat(intervalles).containsExactly(intervalle(URGENCE, "2026-03-11T09:00", "2026-03-13T14:00"),
                intervalle(MEDECINE, "2026-03-13T14:00", "2026-03-15T10:00"));
    }

    @Test
    void doitBornerALaPeriodeUnePresenceCommenceeAvantEtToujoursEnCours() {
        // Arrange
        List<Mouvement> mouvements = List.of(mouvement(URGENCE, "2026-03-01T09:00", NatureMouvement.ADMISSION));

        // Act
        List<CoPresence.Intervalle> intervalles = CoPresence.intervalles(mouvements, DEBUT, FIN);

        // Assert
        assertThat(intervalles).containsExactly(new CoPresence.Intervalle(URGENCE, DEBUT, FIN));
    }

    @Test
    void doitEcarterUnePresenceTermineeAvantLaPeriode() {
        // Arrange
        List<Mouvement> mouvements = List.of(mouvement(URGENCE, "2026-03-01T09:00", NatureMouvement.ADMISSION),
                mouvement(MEDECINE, "2026-03-05T09:00", NatureMouvement.TRANSFERT),
                mouvement(MEDECINE, "2026-03-12T09:00", NatureMouvement.SORTIE));

        // Act
        List<CoPresence.Intervalle> intervalles = CoPresence.intervalles(mouvements, DEBUT, FIN);

        // Assert
        assertThat(intervalles).containsExactly(intervalle(MEDECINE, "2026-03-10T00:00", "2026-03-12T09:00"));
    }

    @Test
    void doitRendreLesIntervallesCommunsDansUneMemeUniteSeulement() {
        // Arrange
        List<CoPresence.Intervalle> index = List.of(intervalle(URGENCE, "2026-03-11T09:00", "2026-03-13T14:00"),
                intervalle(MEDECINE, "2026-03-13T14:00", "2026-03-15T10:00"));
        List<CoPresence.Intervalle> autres = List.of(intervalle(URGENCE, "2026-03-12T00:00", "2026-03-18T00:00"),
                intervalle(CHIRURGIE, "2026-03-11T00:00", "2026-03-19T00:00"),
                intervalle(MEDECINE, "2026-03-15T10:00", "2026-03-16T00:00"));

        // Act
        List<CoPresence.Intervalle> communs = CoPresence.communs(index, autres);

        // Assert
        assertThat(communs).containsExactly(intervalle(URGENCE, "2026-03-12T00:00", "2026-03-13T14:00"));
    }
}
