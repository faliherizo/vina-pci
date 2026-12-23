package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;
import ca.vinaitsolution.pci.surveillance.application.vue.CasPatientVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du port publié des cas des patients (ST-22), exécuté contre la doublure et contre PostgreSQL (LSP). */
public interface DiagnosticsPatientsContrat {

    DiagnosticsPatients.Periode OCTOBRE = new DiagnosticsPatients.Periode(LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"));

    CasRepository cas();

    DiagnosticsPatients diagnostics();

    @Test
    default void doitRendreLesCasDesPatientsDeLaPeriodeBornesIncluses() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        Cas premier = declarer(locataire, patient, LocalDate.parse("2026-10-01"), AcquisitionCas.NOSOCOMIALE);
        Cas dernier = declarer(locataire, patient, LocalDate.parse("2026-10-31"), AcquisitionCas.COMMUNAUTAIRE);
        declarer(locataire, patient, LocalDate.parse("2026-09-30"), AcquisitionCas.NOSOCOMIALE);
        declarer(locataire, UUID.randomUUID(), LocalDate.parse("2026-10-15"), AcquisitionCas.NOSOCOMIALE);

        // Act
        List<CasPatientVue> rendus = diagnostics().cas(locataire, Set.of(patient), OCTOBRE, 10);

        // Assert
        assertThat(rendus).containsExactly(
                new CasPatientVue(dernier.id().valeur(), patient, SurveillanceFabrique.PROGRAMME.valeur(), LocalDate.parse("2026-10-31"),
                        "COMMUNAUTAIRE"),
                new CasPatientVue(premier.id().valeur(), patient, SurveillanceFabrique.PROGRAMME.valeur(), LocalDate.parse("2026-10-01"),
                        "NOSOCOMIALE"));
    }

    @Test
    default void doitIsolerLeTenantEtRespecterLaBorne() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        declarer(locataire, patient, LocalDate.parse("2026-10-10"), AcquisitionCas.NOSOCOMIALE);
        declarer(locataire, patient, LocalDate.parse("2026-10-20"), AcquisitionCas.NOSOCOMIALE);

        // Act
        List<CasPatientVue> bornes = diagnostics().cas(locataire, Set.of(patient), OCTOBRE, 1);

        // Assert
        assertThat(bornes).extracting(CasPatientVue::debut).containsExactly(LocalDate.parse("2026-10-20"));
        assertThat(diagnostics().cas(new LocataireId(UUID.randomUUID()), Set.of(patient), OCTOBRE, 10)).isEmpty();
        assertThat(diagnostics().cas(locataire, Set.of(), OCTOBRE, 10)).isEmpty();
    }

    @Test
    default void doitLireAuDelaDeMillePatientsDansLOrdreDuPort() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID premier = UUID.fromString("00000000-0000-4000-8000-000000000001");
        UUID second = UUID.fromString("ffffffff-0000-4000-8000-000000000001");
        declarer(locataire, second, LocalDate.parse("2026-10-06"), AcquisitionCas.NOSOCOMIALE);
        declarer(locataire, premier, LocalDate.parse("2026-10-05"), AcquisitionCas.NOSOCOMIALE);
        Set<UUID> patients = Stream.concat(Stream.generate(UUID::randomUUID).limit(2_500), Stream.of(premier, second))
                .collect(Collectors.toSet());

        // Act
        List<CasPatientVue> rendus = diagnostics().cas(locataire, patients, OCTOBRE, 10);

        // Assert
        assertThat(rendus).extracting(CasPatientVue::patientId).containsExactly(premier, second);
    }

    @Test
    default void doitDepartagerParLeurIdentifiantLesCasDuMemePatientLeMemeJour() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        Stream.generate(() -> LocalDate.parse("2026-10-12")).limit(5).forEach(jour -> declarer(locataire, patient, jour,
                AcquisitionCas.NOSOCOMIALE));

        // Act
        List<CasPatientVue> rendus = diagnostics().cas(locataire, Set.of(patient), OCTOBRE, 10);

        // Assert
        assertThat(rendus).hasSize(5).extracting(cas -> cas.casId().toString()).isSorted();
    }

    private Cas declarer(LocataireId locataire, UUID patient, LocalDate debut, AcquisitionCas acquisition) {
        Cas declare = Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(patient)),
                new ConstatCas(SurveillanceFabrique.PROGRAMME, Optional.empty(), debut, acquisition), SurveillanceFabrique.AUTEURE,
                SurveillanceFabrique.SIGNALE_LE);
        cas().ajouter(declare);
        return declare;
    }
}
