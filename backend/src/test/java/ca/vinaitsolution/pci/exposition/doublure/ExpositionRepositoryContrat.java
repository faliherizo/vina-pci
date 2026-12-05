package ca.vinaitsolution.pci.exposition.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.vue.CumulVue;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.exception.ExpositionIntrouvable;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denombrements;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ModeDenombrement;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Periode;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique.INTERVENTION;
import static ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique.VENTILATEUR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat des ports du module exposition, exécuté contre la doublure et contre Spring Data JPA / PostgreSQL (LSP, ADR 0009). */
public interface ExpositionRepositoryContrat {

    ExpositionRepository expositions();

    ParametresExpositionRepository parametres();

    ExpositionLecture lecture();

    @Test
    default void doitRelireUneExpositionRetireeDansSonTenantSeulement() {
        // Arrange
        Exposition exposition = ExpositionFabrique.exposition(new LocataireId(UUID.randomUUID()), VENTILATEUR,
                LocalDateTime.parse("2026-03-01T08:00"));
        expositions().ajouter(exposition);
        exposition.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-04T10:00")));

        // Act
        expositions().mettreAJour(exposition);

        // Assert
        assertThat(expositions().charger(exposition.locataire(), exposition.id())).get().usingRecursiveComparison().isEqualTo(exposition);
        assertThat(expositions().charger(new LocataireId(UUID.randomUUID()), exposition.id())).isEmpty();
    }

    /** Actes reçus deux fois (ST-46) : même patient, même type, même début ; un autre patient, type ou début ne compte pas. */
    @Test
    default void doitDireSiUneExpositionDuMemePatientTypeEtDebutExisteDansSonTenant() {
        // Arrange
        LocalDateTime debut = LocalDateTime.parse("2026-03-02T09:30");
        Exposition exposition = ExpositionFabrique.exposition(new LocataireId(UUID.randomUUID()), INTERVENTION, debut);
        expositions().ajouter(exposition);
        Exposition.Declaration declaration = exposition.declaration();

        // Act
        boolean existe = expositions().existe(exposition.locataire(), declaration.patient(), INTERVENTION, debut);

        // Assert
        assertThat(existe).isTrue();
        assertThat(expositions().existe(exposition.locataire(), declaration.patient(), VENTILATEUR, debut)).isFalse();
        assertThat(expositions().existe(exposition.locataire(), declaration.patient(), INTERVENTION, debut.plusMinutes(1))).isFalse();
        assertThat(expositions().existe(exposition.locataire(), new PatientRef(UUID.randomUUID()), INTERVENTION, debut)).isFalse();
    }

    @Test
    default void doitNeVoirAucuneExpositionDUnAutreTenant() {
        // Arrange
        LocalDateTime debut = LocalDateTime.parse("2026-03-02T09:30");
        Exposition exposition = ExpositionFabrique.exposition(new LocataireId(UUID.randomUUID()), INTERVENTION, debut);
        expositions().ajouter(exposition);

        // Act
        boolean existe = expositions().existe(new LocataireId(UUID.randomUUID()), exposition.declaration().patient(), INTERVENTION, debut);

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitRefuserLaMiseAJourDUneExpositionAbsente() {
        // Arrange
        Exposition absente = ExpositionFabrique.exposition(new LocataireId(UUID.randomUUID()), VENTILATEUR, LocalDateTime.parse("2026-03-01T08:00"));

        // Act & Assert
        assertThatExceptionOfType(ExpositionIntrouvable.class).isThrownBy(() -> expositions().mettreAJour(absente));
    }

    @Test
    default void doitListerLesExpositionsDuPatientLesPlusRecentesDAbord() {
        // Arrange
        Exposition ancienne = ExpositionFabrique.exposition(new LocataireId(UUID.randomUUID()), VENTILATEUR, LocalDateTime.parse("2026-03-01T08:00"));
        Exposition recente = new Exposition(new Exposition.Identite(new ExpositionId(
                UUID.randomUUID()), ancienne.locataire()), new Exposition.Declaration(ancienne.declaration().patient(), INTERVENTION,
                ancienne.declaration().installation(), LocalDateTime.parse("2026-03-05T08:00"), ancienne.declaration().origine()),
                Optional.empty());
        expositions().ajouter(ancienne);
        expositions().ajouter(recente);

        // Act
        Page<ExpositionVue> page = lecture().duPatient(ancienne.locataire(), List.of(ancienne.declaration().patient()), new Pagination(1, 1));

        // Assert
        assertThat(page.elements()).extracting(ExpositionVue::id).containsExactly(recente.id().valeur());
        assertThat(page.total()).isEqualTo(2);
        assertThat(page.elements().getFirst().trace().provenance()).isEqualTo("SAISIE");
    }

    @Test
    default void doitListerLesExpositionsDeTousLesDossiersDonnes() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Exposition survivant = ExpositionFabrique.exposition(locataire, VENTILATEUR, LocalDateTime.parse("2026-03-01T08:00"));
        Exposition absorbe = ExpositionFabrique.exposition(locataire, VENTILATEUR, LocalDateTime.parse("2026-02-01T08:00"));
        expositions().ajouter(survivant);
        expositions().ajouter(absorbe);
        expositions().ajouter(ExpositionFabrique.exposition(locataire, VENTILATEUR, LocalDateTime.parse("2026-01-01T08:00")));

        // Act
        Page<ExpositionVue> page = lecture().duPatient(locataire, List.of(survivant.declaration().patient(),
                absorbe.declaration().patient()), new Pagination(1, 10));

        // Assert
        assertThat(page.elements()).extracting(ExpositionVue::patientId)
                .containsExactly(survivant.declaration().patient().valeur(), absorbe.declaration().patient().valeur());
    }

    /** CA-3 : convention unique (jour de début compté, jour de fin non compté), identique en mémoire et en SQL. */
    @Test
    default void doitCumulerJoursEtDebutsSelonLaConvention() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Exposition troisJours = ExpositionFabrique.exposition(locataire, VENTILATEUR, LocalDateTime.parse("2026-03-10T09:00"));
        troisJours.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-13T07:00")));
        Exposition enCours = ExpositionFabrique.exposition(locataire, VENTILATEUR, LocalDateTime.parse("2026-03-30T22:00"));
        Exposition avant = ExpositionFabrique.exposition(locataire, VENTILATEUR, LocalDateTime.parse("2026-02-27T10:00"));
        avant.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-02T10:00")));
        Exposition finie = ExpositionFabrique.exposition(locataire, VENTILATEUR, LocalDateTime.parse("2026-02-01T10:00"));
        finie.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-02-10T10:00")));
        Exposition intervention = ExpositionFabrique.exposition(locataire, INTERVENTION, LocalDateTime.parse("2026-03-15T08:00"));
        intervention.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-15T11:00")));
        Exposition ailleurs = new Exposition(new Exposition.Identite(new ExpositionId(
                UUID.randomUUID()), locataire), new Exposition.Declaration(troisJours.declaration().patient(), VENTILATEUR,
                new InstallationRef(UUID.randomUUID()), LocalDateTime.parse("2026-03-10T09:00"), troisJours.declaration().origine()),
                Optional.empty());
        List.of(troisJours, enCours, avant, finie, intervention, ailleurs).forEach(expositions()::ajouter);

        // Act
        List<CumulVue> cumuls = lecture().cumuls(locataire, ExpositionFabrique.HULL, new Periode(LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-31")));

        // Assert
        assertThat(cumuls).containsExactlyInAnyOrder(new CumulVue(VENTILATEUR.valeur(), 3 + 2 + 1, 2), new CumulVue(INTERVENTION.valeur(), 0, 1));
    }

    @Test
    default void doitRemplacerLesParametresDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ParametresExposition courants = ParametresExposition.initiaux(locataire);
        parametres().enregistrer(courants);
        courants.designer(Optional.of(new CatalogueRef(UUID.randomUUID())));
        courants.definir(new Denombrements(Map.of(VENTILATEUR, ModeDenombrement.JOURS, INTERVENTION, ModeDenombrement.EVENEMENTS)));

        // Act
        parametres().enregistrer(courants);

        // Assert
        assertThat(parametres().charger(locataire)).usingRecursiveComparison().isEqualTo(courants);
        assertThat(parametres().charger(new LocataireId(UUID.randomUUID())).types()).isEmpty();
    }
}
