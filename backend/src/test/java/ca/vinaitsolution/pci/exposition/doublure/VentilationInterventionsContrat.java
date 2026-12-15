package ca.vinaitsolution.pci.exposition.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.application.vue.AttributionInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.exposition.application.vue.CasAttribuableVue;
import ca.vinaitsolution.pci.exposition.application.vue.CompteInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.ValeurInterventionVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port publié {@link VentilationInterventions} (ST-21, ADR 0033), exécuté contre la doublure et contre l'adaptateur
 * sur PostgreSQL et SQL Server (LSP) : attribution à l'intervention la plus récente des 30 jours, dénombrement par valeur, autre tenant. Codes
 * seulement : aucun nom n'est conservé dans l'exposition (ST-37).
 */
public interface VentilationInterventionsContrat {

    ValeurRef INTERVENTION = ExpositionFabrique.INTERVENTION;
    InstallationRef HULL = ExpositionFabrique.HULL;
    LocalDate DEBUT_CAS = LocalDate.parse("2026-03-15");
    PeriodeInterventionsVue MARS = new PeriodeInterventionsVue(INTERVENTION.valeur(), HULL.valeur(), LocalDate.parse("2026-03-01"),
            LocalDate.parse("2026-03-31"));

    ExpositionRepository expositions();

    VentilationInterventions ventilation();

    /** Lieu et moment d'une intervention : patient, installation, type, début. */
    record Lieu(UUID patient, InstallationRef installation, ValeurRef type, String debut) {
    }

    /** Intervention enregistrée avec ses précisions. */
    default void intervention(LocataireId locataire, Lieu lieu, PrecisionsIntervention precisions) {
        Exposition exposition = Exposition.declarer(new Exposition.Identite(new ExpositionId(UUID.randomUUID()), locataire),
                new Exposition.Declaration(new PatientRef(lieu.patient()), lieu.type(), lieu.installation(), LocalDateTime.parse(lieu.debut()),
                        new Exposition.Origine(Provenance.SAISIE, ExpositionFabrique.CONSEILLERE)));
        exposition.preciser(precisions);
        expositions().ajouter(exposition);
    }

    static PrecisionsIntervention chirurgien(String code, String type) {
        return new PrecisionsIntervention(Optional.of(new PrecisionsIntervention.Chirurgien(code)), Optional.of(type));
    }

    static Lieu aHull(UUID patient, String debut) {
        return new Lieu(patient, HULL, INTERVENTION, debut);
    }

    static AttributionInterventionsVue demande(AxeInterventionVue axe, CasAttribuableVue... cas) {
        return new AttributionInterventionsVue(INTERVENTION.valeur(), axe, List.of(cas));
    }

    @Test
    default void doitAttribuerLeCasALInterventionLaPlusRecenteDuPatientDansLaFenetre() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        intervention(locataire, aHull(patient, "2026-02-23T08:00"), chirurgien("C100", "HANCHE"));
        intervention(locataire, aHull(patient, "2026-03-05T08:00"), chirurgien("C200", "GENOU"));
        intervention(locataire, new Lieu(patient, HULL, ExpositionFabrique.VENTILATEUR, "2026-03-13T08:00"), chirurgien("C300", "AUTRE"));
        intervention(locataire, aHull(UUID.randomUUID(), "2026-03-14T08:00"), chirurgien("C400", "AUTRE"));
        CasAttribuableVue cas = new CasAttribuableVue(UUID.randomUUID(), patient, HULL.valeur(), DEBUT_CAS);

        // Act
        Map<UUID, ValeurInterventionVue> valeurs = ventilation().attribuer(locataire, demande(AxeInterventionVue.CHIRURGIEN, cas));

        // Assert
        assertThat(valeurs).containsExactly(Map.entry(cas.id(), new ValeurInterventionVue("C200", "C200", Optional.empty())));
    }

    @Test
    default void doitAttribuerLesCasDePlusDeMillePatients() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        intervention(locataire, aHull(patient, "2026-03-05T08:00"), chirurgien("C200", "GENOU"));
        CasAttribuableVue cas = new CasAttribuableVue(UUID.randomUUID(), patient, HULL.valeur(), DEBUT_CAS);
        List<CasAttribuableVue> tous = Stream.concat(Stream.generate(() -> new CasAttribuableVue(UUID.randomUUID(), UUID.randomUUID(),
                HULL.valeur(), DEBUT_CAS)).limit(2_500), Stream.of(cas)).toList();

        // Act
        Map<UUID, ValeurInterventionVue> valeurs = ventilation().attribuer(locataire,
                new AttributionInterventionsVue(INTERVENTION.valeur(), AxeInterventionVue.CHIRURGIEN, tous));

        // Assert
        assertThat(valeurs).containsExactly(Map.entry(cas.id(), new ValeurInterventionVue("C200", "C200", Optional.empty())));
    }

    @Test
    default void doitBornerLaFenetreATrenteJoursEtALInstallationDuCas() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID limite = UUID.randomUUID();
        UUID horsFenetre = UUID.randomUUID();
        UUID ailleurs = UUID.randomUUID();
        intervention(locataire, aHull(limite, "2026-02-13T08:00"), chirurgien("C100", "HANCHE"));
        intervention(locataire, aHull(horsFenetre, "2026-02-12T08:00"), chirurgien("C100", "HANCHE"));
        intervention(locataire, new Lieu(ailleurs, new InstallationRef(UUID.randomUUID()), INTERVENTION, "2026-03-10T08:00"),
                chirurgien("C100", "HANCHE"));
        CasAttribuableVue casLimite = new CasAttribuableVue(UUID.randomUUID(), limite, HULL.valeur(), DEBUT_CAS);

        // Act
        Map<UUID, ValeurInterventionVue> valeurs = ventilation().attribuer(locataire, demande(AxeInterventionVue.TYPE_CHIRURGIE, casLimite,
                new CasAttribuableVue(UUID.randomUUID(), horsFenetre, HULL.valeur(), DEBUT_CAS),
                new CasAttribuableVue(UUID.randomUUID(), ailleurs, HULL.valeur(), DEBUT_CAS)));

        // Assert
        assertThat(valeurs).containsExactly(Map.entry(casLimite.id(), new ValeurInterventionVue("HANCHE", "HANCHE", Optional.empty())));
    }

    @Test
    default void doitTaireLaValeurDUneInterventionSansPrecision() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        intervention(locataire, aHull(patient, "2026-03-01T08:00"), chirurgien("C100", "HANCHE"));
        intervention(locataire, aHull(patient, "2026-03-10T08:00"), PrecisionsIntervention.AUCUNE);

        // Act
        Map<UUID, ValeurInterventionVue> valeurs = ventilation().attribuer(locataire, demande(AxeInterventionVue.CHIRURGIEN,
                new CasAttribuableVue(UUID.randomUUID(), patient, HULL.valeur(), DEBUT_CAS)));

        // Assert
        assertThat(valeurs).isEmpty();
    }

    @Test
    default void doitCompterLesInterventionsDuTypeParValeurDeLAxe() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        intervention(locataire, aHull(UUID.randomUUID(), "2026-03-01T00:00"), chirurgien("C100", "HANCHE"));
        intervention(locataire, aHull(UUID.randomUUID(), "2026-03-31T23:00"), chirurgien("C100", "GENOU"));
        intervention(locataire, aHull(UUID.randomUUID(), "2026-03-10T08:00"), chirurgien("C200", "HANCHE"));
        intervention(locataire, aHull(UUID.randomUUID(), "2026-03-11T08:00"), PrecisionsIntervention.AUCUNE);
        intervention(locataire, aHull(UUID.randomUUID(), "2026-04-01T08:00"), chirurgien("C100", "HANCHE"));
        intervention(locataire, new Lieu(UUID.randomUUID(), HULL, ExpositionFabrique.VENTILATEUR, "2026-03-10T08:00"), chirurgien("C100", "HANCHE"));
        intervention(new LocataireId(UUID.randomUUID()), aHull(UUID.randomUUID(), "2026-03-10T08:00"), chirurgien("C100", "HANCHE"));

        // Act
        List<CompteInterventionsVue> parChirurgien = ventilation().interventions(locataire, AxeInterventionVue.CHIRURGIEN, MARS);

        // Assert
        assertThat(parChirurgien).containsExactlyInAnyOrder(
                new CompteInterventionsVue(new ValeurInterventionVue("C100", "C100", Optional.empty()), 2),
                new CompteInterventionsVue(new ValeurInterventionVue("C200", "C200", Optional.empty()), 1));
        assertThat(ventilation().interventions(locataire, AxeInterventionVue.TYPE_CHIRURGIE, MARS)).containsExactlyInAnyOrder(
                new CompteInterventionsVue(new ValeurInterventionVue("HANCHE", "HANCHE", Optional.empty()), 2),
                new CompteInterventionsVue(new ValeurInterventionVue("GENOU", "GENOU", Optional.empty()), 1));
    }

    @Test
    default void doitNeRienRendrePourUnAutreTenantOuSansCas() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        intervention(locataire, aHull(patient, "2026-03-10T08:00"), chirurgien("C100", "HANCHE"));
        LocataireId autre = new LocataireId(UUID.randomUUID());

        // Act
        Map<UUID, ValeurInterventionVue> valeurs = ventilation().attribuer(autre, demande(AxeInterventionVue.CHIRURGIEN,
                new CasAttribuableVue(UUID.randomUUID(), patient, HULL.valeur(), DEBUT_CAS)));

        // Assert
        assertThat(valeurs).isEmpty();
        assertThat(ventilation().interventions(autre, AxeInterventionVue.CHIRURGIEN, MARS)).isEmpty();
        assertThat(ventilation().attribuer(locataire, demande(AxeInterventionVue.CHIRURGIEN))).isEmpty();
    }
}
