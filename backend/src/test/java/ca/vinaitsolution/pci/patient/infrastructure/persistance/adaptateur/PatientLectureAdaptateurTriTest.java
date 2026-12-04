package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.pagination.Tri;
import ca.vinaitsolution.pci.patient.application.critere.ChampTriPatient;
import ca.vinaitsolution.pci.patient.application.critere.CriteresLecturePatients;
import ca.vinaitsolution.pci.patient.application.critere.CriteresRecherchePatients;
import ca.vinaitsolution.pci.patient.domaine.valeur.Empreinte;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.sql.PatientLectureSql;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PatientLectureAdaptateurTriTest {

    @Test
    void doitTraduireLeTriParCreationEnColonnesStables() {
        // Act
        String ordre = PatientLectureAdaptateur.ordre(new Tri<>(ChampTriPatient.CREATION, true));

        // Assert
        assertThat(ordre).isEqualTo("p.cree_le DESC, p.id DESC");
    }

    @Test
    void doitTraduireLeTriParNaissance() {
        // Act
        String ordre = PatientLectureAdaptateur.ordre(new Tri<>(ChampTriPatient.DATE_NAISSANCE, false));

        // Assert
        assertThat(ordre).isEqualTo("p.date_naissance ASC, p.id ASC");
    }

    @Test
    void doitNAssemblerQueLesFiltresDesCriteresPresents() {
        // Arrange
        CriteresLecturePatients criteres = new CriteresLecturePatients(Optional.of(new Empreinte("ZW1wcmVpbnRl")), Optional.empty(),
                Optional.empty(), new CriteresRecherchePatients.Page(new Pagination(1, 20),
                new Tri<>(ChampTriPatient.CREATION, false)));

        // Act
        String filtres = PatientLectureAdaptateur.filtres(criteres);

        // Assert
        assertThat(filtres).contains(PatientLectureSql.FILTRE_NOM).doesNotContain(PatientLectureSql.FILTRE_NAISSANCE,
                PatientLectureSql.FILTRE_IDENTIFIANT);
    }
}
