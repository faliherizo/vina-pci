package ca.vinaitsolution.pci.precaution.doublure;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import java.time.LocalDate;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionIntrouvable;
import ca.vinaitsolution.pci.precaution.domaine.valeur.OriginePrecaution;
import java.util.List;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.port.PrecautionLecture;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des ports du module precaution, exécuté contre la doublure et contre Spring Data JPA / Hibernate (LSP, ADR 0009). */
public interface PrecautionRepositoryContrat {

    PrecautionRepository precautions();

    ParametresPrecautionRepository parametres();

    PrecautionLecture lecture();

    @Test
    default void doitRelireUnePrecautionDansSonTenantSeulement() {
        // Arrange
        Precaution precaution = PrecautionFabrique.precaution(new LocataireId(UUID.randomUUID()),
                new PatientRef(UUID.randomUUID()), new InstallationRef(UUID.randomUUID()));
        precautions().ajouter(precaution);

        // Act
        Optional<Precaution> relue = precautions().charger(precaution.locataire(), precaution.id());

        // Assert
        assertThat(relue).get().usingRecursiveComparison().isEqualTo(precaution);
        assertThat(precautions().charger(new LocataireId(UUID.randomUUID()), precaution.id())).isEmpty();
        assertThat(precautions().charger(precaution.locataire(), new PrecautionId(UUID.randomUUID()))).isEmpty();
    }

    @Test
    default void doitConserverLaLevee() {
        // Arrange
        Precaution precaution = PrecautionFabrique.precaution(new LocataireId(UUID.randomUUID()),
                new PatientRef(UUID.randomUUID()), new InstallationRef(UUID.randomUUID()));
        precautions().ajouter(precaution);
        precaution.lever(new Levee(PrecautionFabrique.DEBUT.plusDays(3), PrecautionFabrique.NEGATIVATION));

        // Act
        precautions().mettreAJour(precaution);

        // Assert
        assertThat(precautions().charger(precaution.locataire(), precaution.id())).get().usingRecursiveComparison()
                .isEqualTo(precaution);
    }

    /** ST-48 (R-7) : doublon d'une reprise = même patient, même type, même début, dans le tenant. */
    /** Précaution ajoutée (type {@code CONTACT}, début {@code DEBUT}) d'un patient d'un tenant neuf. */
    private Precaution precautionAjoutee() {
        Precaution precaution = PrecautionFabrique.precaution(new LocataireId(UUID.randomUUID()),
                new PatientRef(UUID.randomUUID()), new InstallationRef(UUID.randomUUID()));
        precautions().ajouter(precaution);
        return precaution;
    }

    @Test
    default void doitTrouverUnePrecautionDuMemeTypeEtDuMemeDebut() {
        // Arrange
        Precaution precaution = precautionAjoutee();

        // Act
        boolean existe = precautions().existe(precaution.locataire(), precaution.declaration().patient(), PrecautionFabrique.CONTACT,
                PrecautionFabrique.DEBUT);

        // Assert
        assertThat(existe).isTrue();
    }

    @Test
    default void doitDistinguerUnAutreTypeAuMemeDebut() {
        // Arrange
        Precaution precaution = precautionAjoutee();

        // Act
        boolean existe = precautions().existe(precaution.locataire(), precaution.declaration().patient(), PrecautionFabrique.NEGATIVATION,
                PrecautionFabrique.DEBUT);

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitDistinguerUnAutreDebutDuMemeType() {
        // Arrange
        Precaution precaution = precautionAjoutee();

        // Act
        boolean existe = precautions().existe(precaution.locataire(), precaution.declaration().patient(), PrecautionFabrique.CONTACT,
                PrecautionFabrique.DEBUT.plusMinutes(1));

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitDistinguerUnAutrePatient() {
        // Arrange
        Precaution precaution = precautionAjoutee();

        // Act
        boolean existe = precautions().existe(precaution.locataire(), new PatientRef(UUID.randomUUID()), PrecautionFabrique.CONTACT,
                PrecautionFabrique.DEBUT);

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitIgnorerLaPrecautionDUnAutreTenant() {
        // Arrange
        Precaution precaution = precautionAjoutee();

        // Act
        boolean existe = precautions().existe(new LocataireId(UUID.randomUUID()), precaution.declaration().patient(),
                PrecautionFabrique.CONTACT, PrecautionFabrique.DEBUT);

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitListerLesPrecautionsVisiblesDuPatientDeLaPlusRecenteALaPlusAncienne() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        PatientRef patient = new PatientRef(UUID.randomUUID());
        InstallationRef hull = new InstallationRef(UUID.randomUUID());
        InstallationRef gatineau = new InstallationRef(UUID.randomUUID());
        Precaution ancienne = Precaution.declarer(new PrecautionId(UUID.randomUUID()), locataire,
                PrecautionFabrique.declaration(patient, hull, PrecautionFabrique.DEBUT));
        ancienne.lever(new Levee(PrecautionFabrique.DEBUT.plusDays(1), PrecautionFabrique.NEGATIVATION));
        precautions().ajouter(ancienne);
        precautions().ajouter(Precaution.declarer(new PrecautionId(UUID.randomUUID()), locataire,
                PrecautionFabrique.declaration(patient, hull, PrecautionFabrique.DEBUT.plusDays(5))));
        precautions().ajouter(Precaution.declarer(new PrecautionId(UUID.randomUUID()), locataire,
                PrecautionFabrique.declaration(patient, gatineau, PrecautionFabrique.DEBUT.plusDays(2))));
        precautions().ajouter(PrecautionFabrique.precaution(locataire, new PatientRef(UUID.randomUUID()), hull));

        // Act
        Page<PrecautionVue> page = lecture().precautions(locataire, List.of(patient), Optional.of(Set.of(hull)), new Pagination(1, 10));

        // Assert
        assertThat(page.total()).isEqualTo(2);
        assertThat(page.elements()).extracting(PrecautionVue::debut)
                .containsExactly(PrecautionFabrique.DEBUT.plusDays(5), PrecautionFabrique.DEBUT);
        assertThat(page.elements().getLast().levee()).contains(new PrecautionVue.LeveeVue(PrecautionFabrique.DEBUT.plusDays(1),
                PrecautionFabrique.NEGATIVATION.valeur()));
        assertThat(lecture().precautions(locataire, List.of(patient), Optional.empty(), new Pagination(1, 1)).total()).isEqualTo(3);
        assertThat(lecture().precautions(locataire, List.of(patient), Optional.of(Set.of()), new Pagination(1, 10)).elements()).isEmpty();
    }

    @Test
    default void doitRemplacerLaDesignationDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ParametresPrecaution courants = ParametresPrecaution.initiaux(locataire);
        courants.designer(new ParametresPrecaution.Designation(Optional.of(new CatalogueRef(UUID.randomUUID())),
                Optional.of(new CatalogueRef(UUID.randomUUID())), Optional.empty()));
        parametres().enregistrer(courants);
        courants.designer(new ParametresPrecaution.Designation(Optional.empty(), Optional.empty(),
                Optional.of(new CatalogueRef(UUID.randomUUID()))));

        // Act
        parametres().enregistrer(courants);

        // Assert
        assertThat(parametres().charger(locataire)).usingRecursiveComparison().isEqualTo(courants);
        assertThat(parametres().charger(new LocataireId(UUID.randomUUID())).designation().types()).isEmpty();
    }

    @Test
    default void doitListerLesPrecautionsDeTousLesDossiersDonnes() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        PatientRef survivant = new PatientRef(UUID.randomUUID());
        PatientRef absorbe = new PatientRef(UUID.randomUUID());
        InstallationRef hull = new InstallationRef(UUID.randomUUID());
        precautions().ajouter(PrecautionFabrique.precaution(locataire, survivant, hull));
        precautions().ajouter(PrecautionFabrique.precaution(locataire, absorbe, hull));
        precautions().ajouter(PrecautionFabrique.precaution(locataire, new PatientRef(UUID.randomUUID()), hull));

        // Act
        Page<PrecautionVue> page = lecture().precautions(locataire, List.of(survivant, absorbe), Optional.of(Set.of(hull)),
                new Pagination(1, 10));

        // Assert
        assertThat(page.elements()).extracting(PrecautionVue::patientId).containsExactlyInAnyOrder(survivant.valeur(), absorbe.valeur());
    }

    /** ST-54, CA-4 : l'origine d'une précaution reprise est relue, et survit à la levée de la précaution. */
    @Test
    default void doitConserverLOrigineApresLaLevee() {
        // Arrange
        Precaution precaution = PrecautionFabrique.precaution(new LocataireId(UUID.randomUUID()),
                new PatientRef(UUID.randomUUID()), new InstallationRef(UUID.randomUUID()));
        precautions().ajouter(precaution);
        precautions().annoter(precaution.locataire(), precaution.id(), new OriginePrecaution(Optional.of("Notes"),
                Optional.of(LocalDate.parse("2025-03-10")), Optional.of("POSITIF")));
        precaution.lever(new Levee(PrecautionFabrique.DEBUT.plusDays(3), PrecautionFabrique.NEGATIVATION));

        // Act
        precautions().mettreAJour(precaution);

        // Assert
        assertThat(lecture().precautions(precaution.locataire(), List.of(precaution.declaration().patient()), Optional.empty(),
                new Pagination(1, 10)).elements()).singleElement().extracting(PrecautionVue::origine).isEqualTo(Optional.of(
                new PrecautionVue.Origine(Optional.of("Notes"), Optional.of(LocalDate.parse("2025-03-10")), Optional.of("POSITIF"))));
    }

    /** ST-54 : annoter une précaution absente du tenant est refusé (introuvable). */
    @Test
    default void doitRefuserLAnnotationDUnePrecautionAbsente() {
        // Arrange
        OriginePrecaution origine = new OriginePrecaution(Optional.of("Notes"), Optional.empty(), Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(PrecautionIntrouvable.class).isThrownBy(() -> precautions().annoter(new LocataireId(UUID.randomUUID()),
                new PrecautionId(UUID.randomUUID()), origine));
    }
}
