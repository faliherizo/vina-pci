package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.CoPresences;
import ca.vinaitsolution.pci.parcours.application.vue.CoPresenceVue;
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
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Co-présences par unité (ST-17, règles 1 et 4 ; ST-70 d), exécutées contre chaque moteur : intervalles communs par unité, transfert
 * annulé ignoré, bornes de la période, tenant isolé. Le patient index entre en A à 8 h, passe en B à midi et sort à 16 h.
 */
public interface CoPresencesContrat {

    LocalDateTime MATIN = LocalDateTime.parse("2026-11-02T08:00");
    InstallationRef HULL = new InstallationRef(UUID.fromString("5d1c0000-0000-4000-8000-0000000000c1"));
    CoPresences.Periode JOURNEE = new CoPresences.Periode(MATIN.minusHours(8), MATIN.plusHours(16));

    SejourRepository sejours();

    CoPresences coPresences();

    /** Unités A et B du patient index. */
    record Unites(UniteRef a, UniteRef b) {
    }

    @Test
    default void doitRendreLesIntervallesCommunsParUnite() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Unites unites = nouvellesUnites();
        PatientRef index = indexAdmis(locataire, unites);
        PatientRef bref = new PatientRef(UUID.randomUUID());
        Sejour sejourBref = admettre(locataire, bref, unites.a(), MATIN.plusHours(2));
        sejourBref.sortir(MATIN.plusHours(3));
        sejours().mettreAJour(sejourBref);
        PatientRef present = new PatientRef(UUID.randomUUID());
        admettre(locataire, present, unites.b(), MATIN.plusHours(6));
        admettre(locataire, new PatientRef(UUID.randomUUID()), new UniteRef(UUID.randomUUID()), MATIN);

        // Act
        List<CoPresenceVue> trouvees = coPresences().coPresences(locataire, index.valeur().toString(), JOURNEE);

        // Assert
        assertThat(trouvees).extracting(CoPresenceVue::patientId, CoPresenceVue::installationId, CoPresenceVue::uniteId,
                        CoPresenceVue::debut, CoPresenceVue::fin)
                .containsExactly(tuple(bref.valeur(), HULL.valeur(), unites.a().valeur(), MATIN.plusHours(2), MATIN.plusHours(3)),
                        tuple(present.valeur(), HULL.valeur(), unites.b().valeur(), MATIN.plusHours(6), MATIN.plusHours(8)));
    }

    @Test
    default void doitDepartagerParLePatientDesVoisinsArrivesAuMemeMoment() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Unites unites = nouvellesUnites();
        PatientRef index = indexAdmis(locataire, unites);
        PatientRef premier = new PatientRef(UUID.fromString("00000000-0000-4000-8000-000000000001"));
        PatientRef second = new PatientRef(UUID.fromString("00000000-0000-4000-8000-000000000002"));
        Mouvement arrivee = new Mouvement(unites.a(), MATIN.plusHours(1), NatureMouvement.ADMISSION);
        admettre(new SejourId(UUID.fromString("00000000-0000-4000-8000-0000000000a1")), locataire, second, arrivee);
        admettre(new SejourId(UUID.fromString("00000000-0000-4000-8000-0000000000a2")), locataire, premier, arrivee);

        // Act
        List<CoPresenceVue> trouvees = coPresences().coPresences(locataire, index.valeur().toString(), JOURNEE);

        // Assert
        assertThat(trouvees).extracting(CoPresenceVue::patientId).containsExactly(premier.valeur(), second.valeur());
    }

    @Test
    default void doitIgnorerUnTransfertAnnule() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Unites unites = nouvellesUnites();
        PatientRef index = indexAdmis(locataire, unites);
        Sejour sejour = admettre(locataire, new PatientRef(UUID.randomUUID()), unites.a(), MATIN.plusHours(1));
        sejour.transferer(new UniteRef(UUID.randomUUID()), MATIN.plusHours(2));
        sejour.annuler(NatureMouvement.TRANSFERT, MATIN.plusHours(3));
        sejours().mettreAJour(sejour);

        // Act
        List<CoPresenceVue> trouvees = coPresences().coPresences(locataire, index.valeur().toString(), JOURNEE);

        // Assert
        assertThat(trouvees).extracting(CoPresenceVue::debut, CoPresenceVue::fin)
                .containsExactly(tuple(MATIN.plusHours(1), MATIN.plusHours(4)));
    }

    @Test
    default void doitBornerLesIntervallesALaPeriode() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Unites unites = nouvellesUnites();
        PatientRef index = indexAdmis(locataire, unites);
        admettre(locataire, new PatientRef(UUID.randomUUID()), unites.a(), MATIN.minusDays(1));

        // Act
        List<CoPresenceVue> trouvees = coPresences().coPresences(locataire, index.valeur().toString(),
                new CoPresences.Periode(MATIN.plusHours(1), MATIN.plusHours(2)));

        // Assert
        assertThat(trouvees).extracting(CoPresenceVue::debut, CoPresenceVue::fin)
                .containsExactly(tuple(MATIN.plusHours(1), MATIN.plusHours(2)));
    }

    @Test
    default void doitIgnorerUnVoisinSortiAvantLArriveeDuPatientIndex() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Unites unites = nouvellesUnites();
        PatientRef index = indexAdmis(locataire, unites);
        Sejour parti = admettre(locataire, new PatientRef(UUID.randomUUID()), unites.a(), MATIN.minusHours(6));
        parti.sortir(MATIN.minusHours(1));
        sejours().mettreAJour(parti);

        // Act
        List<CoPresenceVue> trouvees = coPresences().coPresences(locataire, index.valeur().toString(), JOURNEE);

        // Assert
        assertThat(trouvees).isEmpty();
    }

    @Test
    default void doitIsolerLesTenants() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Unites unites = nouvellesUnites();
        PatientRef index = indexAdmis(locataire, unites);
        LocataireId autre = new LocataireId(UUID.randomUUID());
        admettre(autre, new PatientRef(UUID.randomUUID()), unites.a(), MATIN);

        // Act
        List<CoPresenceVue> trouvees = coPresences().coPresences(autre, index.valeur().toString(), JOURNEE);

        // Assert
        assertThat(trouvees).isEmpty();
    }

    private static Unites nouvellesUnites() {
        return new Unites(new UniteRef(UUID.randomUUID()), new UniteRef(UUID.randomUUID()));
    }

    private PatientRef indexAdmis(LocataireId locataire, Unites unites) {
        PatientRef index = new PatientRef(UUID.randomUUID());
        Sejour sejour = admettre(locataire, index, unites.a(), MATIN);
        sejour.transferer(unites.b(), MATIN.plusHours(4));
        sejour.sortir(MATIN.plusHours(8));
        sejours().mettreAJour(sejour);
        return index;
    }

    private Sejour admettre(LocataireId tenant, PatientRef patient, UniteRef unite, LocalDateTime admission) {
        return admettre(new SejourId(UUID.randomUUID()), tenant, patient, new Mouvement(unite, admission, NatureMouvement.ADMISSION));
    }

    /** Séjour d'identifiant imposé : l'ordre de lecture du moteur suit alors l'identifiant du séjour, non celui du patient. */
    private Sejour admettre(SejourId id, LocataireId tenant, PatientRef patient, Mouvement admission) {
        Sejour sejour = Sejour.admettre(id, tenant, new ContexteSejour(patient, HULL,
                new NumeroVisite("V-" + UUID.randomUUID().toString().substring(0, 8))), admission);
        sejours().ajouter(sejour);
        return sejour;
    }
}
