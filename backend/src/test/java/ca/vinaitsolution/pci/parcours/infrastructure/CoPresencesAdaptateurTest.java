package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.CoPresences;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.vue.CoPresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/** Co-présences par unité et séjour en cours (ST-17, règles 1 et 4) sur PostgreSQL réel, RLS comprise. */
class CoPresencesAdaptateurTest extends IntegrationPostgres {

    private static final LocalDateTime MATIN = LocalDateTime.parse("2026-11-02T08:00");
    private static final InstallationRef HULL = new InstallationRef(UUID.randomUUID());
    private static final CoPresences.Periode JOURNEE = new CoPresences.Periode(MATIN.minusHours(8), MATIN.plusHours(16));

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private CoPresences coPresences;

    @Autowired
    private RepertoireSejours repertoire;

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UniteRef uniteA = new UniteRef(UUID.randomUUID());
    private final UniteRef uniteB = new UniteRef(UUID.randomUUID());
    private final PatientRef index = new PatientRef(UUID.randomUUID());

    @BeforeEach
    void admettreLePatientIndex() {
        Sejour sejour = admettre(locataire, index, uniteA, MATIN);
        sejour.transferer(uniteB, MATIN.plusHours(4));
        sejour.sortir(MATIN.plusHours(8));
        sejours.mettreAJour(sejour);
    }

    @Test
    void doitRendreLesIntervallesCommunsParUnite() {
        // Arrange
        PatientRef bref = new PatientRef(UUID.randomUUID());
        Sejour sejourBref = admettre(locataire, bref, uniteA, MATIN.plusHours(2));
        sejourBref.sortir(MATIN.plusHours(3));
        sejours.mettreAJour(sejourBref);
        PatientRef present = new PatientRef(UUID.randomUUID());
        admettre(locataire, present, uniteB, MATIN.plusHours(6));
        admettre(locataire, new PatientRef(UUID.randomUUID()), new UniteRef(UUID.randomUUID()), MATIN);

        // Act
        List<CoPresenceVue> trouvees = coPresences.coPresences(locataire, index.valeur().toString(), JOURNEE);

        // Assert
        assertThat(trouvees).extracting(CoPresenceVue::patientId, CoPresenceVue::installationId, CoPresenceVue::uniteId,
                        CoPresenceVue::debut, CoPresenceVue::fin)
                .containsExactly(tuple(bref.valeur(), HULL.valeur(), uniteA.valeur(), MATIN.plusHours(2), MATIN.plusHours(3)),
                        tuple(present.valeur(), HULL.valeur(), uniteB.valeur(), MATIN.plusHours(6), MATIN.plusHours(8)));
    }

    @Test
    void doitIgnorerUnTransfertAnnule() {
        // Arrange
        PatientRef reste = new PatientRef(UUID.randomUUID());
        Sejour sejour = admettre(locataire, reste, uniteA, MATIN.plusHours(1));
        sejour.transferer(new UniteRef(UUID.randomUUID()), MATIN.plusHours(2));
        sejour.annuler(NatureMouvement.TRANSFERT, MATIN.plusHours(3));
        sejours.mettreAJour(sejour);

        // Act
        List<CoPresenceVue> trouvees = coPresences.coPresences(locataire, index.valeur().toString(), JOURNEE);

        // Assert
        assertThat(trouvees).singleElement().satisfies(presence -> {
            assertThat(presence.debut()).isEqualTo(MATIN.plusHours(1));
            assertThat(presence.fin()).isEqualTo(MATIN.plusHours(4));
        });
    }

    @Test
    void doitBornerLesIntervallesALaPeriode() {
        // Arrange
        admettre(locataire, new PatientRef(UUID.randomUUID()), uniteA, MATIN.minusDays(1));

        // Act
        List<CoPresenceVue> trouvees = coPresences.coPresences(locataire, index.valeur().toString(),
                new CoPresences.Periode(MATIN.plusHours(1), MATIN.plusHours(2)));

        // Assert
        assertThat(trouvees).singleElement().satisfies(presence -> {
            assertThat(presence.debut()).isEqualTo(MATIN.plusHours(1));
            assertThat(presence.fin()).isEqualTo(MATIN.plusHours(2));
        });
    }

    @Test
    void doitIsolerLesTenants() {
        // Arrange
        LocataireId autre = new LocataireId(UUID.randomUUID());
        admettre(autre, new PatientRef(UUID.randomUUID()), uniteA, MATIN);

        // Act
        List<CoPresenceVue> trouvees = coPresences.coPresences(autre, index.valeur().toString(), JOURNEE);

        // Assert
        assertThat(trouvees).isEmpty();
    }

    @Test
    void doitTrouverLeSejourEnCoursAUnMoment() {
        // Act
        Optional<SejourRefVue> pendant = repertoire.enCoursLe(locataire, index.valeur().toString(), MATIN.plusHours(5));

        // Assert
        assertThat(pendant).get().extracting(SejourRefVue::admisLe).isEqualTo(MATIN);
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, 8 * 60})
    void doitIgnorerUnMomentHorsDuSejour(long minutesApresAdmission) {
        // Act
        Optional<SejourRefVue> sejour = repertoire.enCoursLe(locataire, index.valeur().toString(), MATIN.plusMinutes(minutesApresAdmission));

        // Assert
        assertThat(sejour).isEmpty();
    }

    private Sejour admettre(LocataireId tenant, PatientRef patient, UniteRef unite, LocalDateTime admission) {
        Sejour sejour = Sejour.admettre(new SejourId(UUID.randomUUID()), tenant, new ContexteSejour(patient, HULL,
                new NumeroVisite("V-" + UUID.randomUUID().toString().substring(0, 8))), new Mouvement(unite, admission, NatureMouvement.ADMISSION));
        sejours.ajouter(sejour);
        return sejour;
    }
}
