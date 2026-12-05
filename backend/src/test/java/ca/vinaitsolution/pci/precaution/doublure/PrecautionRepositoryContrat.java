package ca.vinaitsolution.pci.precaution.doublure;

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
    @Test
    default void doitTrouverUnePrecautionDuMemeTypeEtDuMemeDebut() {
        // Arrange
        Precaution precaution = PrecautionFabrique.precaution(new LocataireId(UUID.randomUUID()),
                new PatientRef(UUID.randomUUID()), new InstallationRef(UUID.randomUUID()));
        precautions().ajouter(precaution);
        PatientRef patient = precaution.declaration().patient();

        // Act
        boolean existe = precautions().existe(precaution.locataire(), patient, PrecautionFabrique.CONTACT, PrecautionFabrique.DEBUT);

        // Assert
        assertThat(existe).isTrue();
        assertThat(precautions().existe(precaution.locataire(), patient, PrecautionFabrique.NEGATIVATION, PrecautionFabrique.DEBUT)).isFalse();
        assertThat(precautions().existe(precaution.locataire(), patient, PrecautionFabrique.CONTACT,
                PrecautionFabrique.DEBUT.plusMinutes(1))).isFalse();
        assertThat(precautions().existe(precaution.locataire(), new PatientRef(UUID.randomUUID()), PrecautionFabrique.CONTACT,
                PrecautionFabrique.DEBUT)).isFalse();
        assertThat(precautions().existe(new LocataireId(UUID.randomUUID()), patient, PrecautionFabrique.CONTACT,
                PrecautionFabrique.DEBUT)).isFalse();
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
}
