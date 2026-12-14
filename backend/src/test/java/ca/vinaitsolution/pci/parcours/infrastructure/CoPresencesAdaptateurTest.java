package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.CoPresences;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.parcours.doublure.CoPresencesContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** {@link CoPresencesContrat} et séjour en cours (ST-17, règles 1 et 4) sur PostgreSQL réel, RLS comprise. */
class CoPresencesAdaptateurTest extends IntegrationPostgres implements CoPresencesContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private CoPresences coPresences;

    @Autowired
    private RepertoireSejours repertoire;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public CoPresences coPresences() {
        return coPresences;
    }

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
