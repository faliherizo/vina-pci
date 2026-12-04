package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresReadmission;
import ca.vinaitsolution.pci.parcours.application.port.MesureReadmissions;
import ca.vinaitsolution.pci.parcours.application.vue.ReadmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.TypeAdmissionVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.CodeSource;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteClinique;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port {@link MesureReadmissions} (ST-18), exécuté contre la doublure et contre l'adaptateur PostgreSQL (LSP) : séjours index
 * (installation, sortie dans la période, bornes incluses), première admission ultérieure du même patient dans le tenant, délai inclus,
 * détail de la sortie la plus récente à la plus ancienne ; ST-33 : admissions d'un type programmé passées, admissions sans type
 * retenues, types d'admission distincts du seul tenant.
 */
public interface MesureReadmissionsContrat {

    InstallationRef HULL = new InstallationRef(UUID.fromString("5d1c0000-0000-4000-8000-0000000000a1"));
    InstallationRef GATINEAU = new InstallationRef(UUID.fromString("5d1c0000-0000-4000-8000-0000000000a2"));
    TypeAdmissionVue ELECTIVE = new TypeAdmissionVue("CLINIBASE", "E");

    SejourRepository sejours();

    MesureReadmissions mesure();

    /** Séjour du patient à l'installation, admis au moment donné et toujours ouvert. */
    static Sejour admis(LocataireId locataire, UUID patient, InstallationRef installation, String admission) {
        return Sejour.admettre(new SejourId(UUID.randomUUID()), locataire,
                new ContexteSejour(new PatientRef(patient), installation, new NumeroVisite(UUID.randomUUID().toString().substring(0, 30))),
                new Mouvement(new UniteRef(UUID.randomUUID()), LocalDateTime.parse(admission), NatureMouvement.ADMISSION));
    }

    /** Séjour du patient à Hull, admis le 1er septembre 2026 et sorti au moment donné. */
    static Sejour sorti(LocataireId locataire, UUID patient, String sortie) {
        Sejour sejour = admis(locataire, patient, HULL, "2026-09-01T08:00");
        sejour.sortir(LocalDateTime.parse(sortie));
        return sejour;
    }

    /** Séjour du patient admis au moment donné, du type d'admission reçu (système, code). */
    static Sejour admisDuType(LocataireId locataire, UUID patient, String admission, TypeAdmissionVue type) {
        Sejour sejour = admis(locataire, patient, GATINEAU, admission);
        sejour.completerContexte(new ContexteClinique(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.of(new CodeSource(type.systeme(), type.code()))));
        return sejour;
    }

    static CriteresReadmission octobre(int delaiJours, Pagination pagination) {
        return new CriteresReadmission(HULL.valeur(), LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"), delaiJours, pagination,
                Set.of());
    }

    static CriteresReadmission octobreHorsProgrammees(Set<TypeAdmissionVue> programmees) {
        return new CriteresReadmission(HULL.valeur(), LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"), 30,
                new Pagination(1, 20), programmees);
    }

    /** ST-33, R-4 : une admission de retour d'un type programmé n'est pas une réadmission. */
    @Test
    default void doitIgnorerUneReadmissionProgrammee() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        sejours().ajouter(sorti(locataire, patient, "2026-10-10T10:00"));
        sejours().ajouter(admisDuType(locataire, patient, "2026-10-20T09:00", ELECTIVE));

        // Act
        long readmissions = mesure().readmissions(locataire, octobreHorsProgrammees(Set.of(ELECTIVE)));

        // Assert
        assertThat(readmissions).isZero();
    }

    /** ST-33, H-2 : une admission programmée n'éteint pas l'examen ; la première admission non programmée du délai est retenue. */
    @Test
    default void doitRetenirLaPremiereReadmissionNonProgrammee() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        sejours().ajouter(sorti(locataire, patient, "2026-10-10T10:00"));
        sejours().ajouter(admisDuType(locataire, patient, "2026-10-12T09:00", ELECTIVE));
        Sejour urgente = admisDuType(locataire, patient, "2026-10-25T09:00", new TypeAdmissionVue("CLINIBASE", "U"));
        sejours().ajouter(urgente);

        // Act
        Page<ReadmissionVue> detail = mesure().detail(locataire, octobreHorsProgrammees(Set.of(ELECTIVE)));

        // Assert
        assertThat(detail.total()).isEqualTo(1);
        assertThat(detail.elements()).extracting(ReadmissionVue::sejourReadmission).containsExactly(Optional.of(urgente.id().valeur()));
    }

    /** ST-33, R-5 : une admission sans type reste comptée ; un même code d'un autre système source n'est pas programmé. */
    @Test
    default void doitCompterUneReadmissionSansTypeOuDUnAutreSysteme() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID sansType = UUID.randomUUID();
        UUID autreSysteme = UUID.randomUUID();
        sejours().ajouter(sorti(locataire, sansType, "2026-10-10T10:00"));
        sejours().ajouter(admis(locataire, sansType, GATINEAU, "2026-10-20T09:00"));
        sejours().ajouter(sorti(locataire, autreSysteme, "2026-10-11T10:00"));
        sejours().ajouter(admisDuType(locataire, autreSysteme, "2026-10-21T09:00", new TypeAdmissionVue("SICHELD", "E")));

        // Act
        long readmissions = mesure().readmissions(locataire, octobreHorsProgrammees(Set.of(ELECTIVE)));

        // Assert
        assertThat(readmissions).isEqualTo(2);
    }

    /** ST-33, R-6 : un séjour index programmé reste un séjour index. */
    @Test
    default void doitGarderUnSejourIndexProgramme() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour index = sorti(locataire, UUID.randomUUID(), "2026-10-10T10:00");
        index.completerContexte(new ContexteClinique(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.of(new CodeSource(ELECTIVE.systeme(), ELECTIVE.code()))));
        sejours().ajouter(index);

        // Act
        long sejoursIndex = mesure().sejoursIndex(locataire, octobreHorsProgrammees(Set.of(ELECTIVE)));

        // Assert
        assertThat(sejoursIndex).isEqualTo(1);
    }

    /** ST-33, R-3 : sans type tenu pour programmé, une réadmission d'un type reçu compte comme en ST-18. */
    @Test
    default void doitCompterUneReadmissionTypeeSansExclusionDemandee() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        sejours().ajouter(sorti(locataire, patient, "2026-10-10T10:00"));
        sejours().ajouter(admisDuType(locataire, patient, "2026-10-20T09:00", ELECTIVE));

        // Act
        long readmissions = mesure().readmissions(locataire, octobre(30, new Pagination(1, 20)));

        // Assert
        assertThat(readmissions).isEqualTo(1);
    }

    /** ST-33, R-7 : types d'admission distincts du seul tenant, triés par système puis code. */
    @Test
    default void doitListerLesTypesDAdmissionDistinctsDuSeulTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        sejours().ajouter(admisDuType(locataire, UUID.randomUUID(), "2026-10-20T09:00", new TypeAdmissionVue("SICHELD", "E")));
        sejours().ajouter(admisDuType(locataire, UUID.randomUUID(), "2026-10-21T09:00", ELECTIVE));
        sejours().ajouter(admisDuType(locataire, UUID.randomUUID(), "2026-10-22T09:00", ELECTIVE));
        sejours().ajouter(admis(locataire, UUID.randomUUID(), GATINEAU, "2026-10-23T09:00"));
        sejours().ajouter(admisDuType(new LocataireId(UUID.randomUUID()), UUID.randomUUID(), "2026-10-24T09:00",
                new TypeAdmissionVue("AUTRE", "R")));

        // Act
        List<TypeAdmissionVue> types = mesure().typesAdmission(locataire);

        // Assert
        assertThat(types).containsExactly(ELECTIVE, new TypeAdmissionVue("SICHELD", "E"));
    }

    @Test
    default void doitCompterLesSejoursIndexDeLInstallationSortisDansLaPeriodeBornesIncluses() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        sejours().ajouter(sorti(locataire, UUID.randomUUID(), "2026-10-01T00:00"));
        sejours().ajouter(sorti(locataire, UUID.randomUUID(), "2026-10-31T23:59"));
        sejours().ajouter(sorti(locataire, UUID.randomUUID(), "2026-11-01T00:00"));
        sejours().ajouter(sorti(locataire, UUID.randomUUID(), "2026-09-30T23:59"));
        sejours().ajouter(admis(locataire, UUID.randomUUID(), HULL, "2026-10-05T08:00"));
        Sejour ailleurs = admis(locataire, UUID.randomUUID(), GATINEAU, "2026-10-02T08:00");
        ailleurs.sortir(LocalDateTime.parse("2026-10-10T08:00"));
        sejours().ajouter(ailleurs);
        sejours().ajouter(sorti(new LocataireId(UUID.randomUUID()), UUID.randomUUID(), "2026-10-10T08:00"));

        // Act
        long index = mesure().sejoursIndex(locataire, octobre(30, new Pagination(1, 20)));

        // Assert
        assertThat(index).isEqualTo(2);
    }

    @Test
    default void doitApparierLaPremiereAdmissionUlterieureDuMemePatientNImporteOuDansLeTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        Sejour index = sorti(locataire, patient, "2026-10-10T10:00");
        Sejour premiere = admis(locataire, patient, GATINEAU, "2026-10-20T09:00");
        sejours().ajouter(index);
        sejours().ajouter(admis(locataire, patient, HULL, "2026-10-25T08:00"));
        sejours().ajouter(premiere);

        // Act
        Page<ReadmissionVue> detail = mesure().detail(locataire, octobre(30, new Pagination(1, 20)));

        // Assert
        assertThat(detail.total()).isEqualTo(1);
        assertThat(detail.elements()).containsExactly(new ReadmissionVue(index.id().valeur(), index.contexte().numero().valeur(),
                LocalDateTime.parse("2026-10-10T10:00"), patient, Optional.of(premiere.id().valeur()), Optional.of(GATINEAU.valeur()),
                LocalDateTime.parse("2026-10-20T09:00"), 10));
    }

    @Test
    default void doitIgnorerLesAdmissionsHorsDelaiDUnAutrePatientOuDUnAutreTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        sejours().ajouter(sorti(locataire, patient, "2026-10-10T10:00"));
        sejours().ajouter(admis(locataire, patient, GATINEAU, "2026-10-10T10:00"));
        sejours().ajouter(admis(locataire, patient, GATINEAU, "2026-11-09T10:01"));
        sejours().ajouter(admis(locataire, UUID.randomUUID(), GATINEAU, "2026-10-15T08:00"));
        sejours().ajouter(admis(new LocataireId(UUID.randomUUID()), patient, GATINEAU, "2026-10-15T08:00"));

        // Act
        long readmissions = mesure().readmissions(locataire, octobre(30, new Pagination(1, 20)));

        // Assert
        assertThat(readmissions).isZero();
    }

    @Test
    default void doitCompterUneReadmissionAuDernierInstantDuDelai() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        sejours().ajouter(sorti(locataire, patient, "2026-10-10T10:00"));
        sejours().ajouter(admis(locataire, patient, GATINEAU, "2026-11-09T10:00"));

        // Act
        long readmissions = mesure().readmissions(locataire, octobre(30, new Pagination(1, 20)));

        // Assert
        assertThat(readmissions).isEqualTo(1);
    }

    @Test
    default void doitPaginerLeDetailDeLaSortieLaPlusRecenteALaPlusAncienne() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        List.of("2026-10-15T08:00", "2026-10-25T08:00", "2026-10-05T08:00").forEach(sortie -> {
            UUID patient = UUID.randomUUID();
            sejours().ajouter(sorti(locataire, patient, sortie));
            sejours().ajouter(admis(locataire, patient, GATINEAU, "2026-10-28T08:00"));
        });

        // Act
        Page<ReadmissionVue> page = mesure().detail(locataire, octobre(30, new Pagination(1, 2)));

        // Assert
        assertThat(page.total()).isEqualTo(3);
        assertThat(page.elements()).extracting(ReadmissionVue::sortiLe)
                .containsExactly(LocalDateTime.parse("2026-10-25T08:00"), LocalDateTime.parse("2026-10-15T08:00"));
    }
}
