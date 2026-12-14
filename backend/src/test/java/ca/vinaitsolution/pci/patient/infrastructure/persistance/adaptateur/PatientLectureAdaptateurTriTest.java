package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Tri;
import ca.vinaitsolution.pci.patient.application.critere.ChampTriPatient;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

/** Correspondance codée champ → attributs : identifiant en dernier, dans le même sens, pour des pages stables. */
class PatientLectureAdaptateurTriTest {

    @Test
    void doitTraduireLeTriParCreationEnAttributsStables() {
        // Act
        Sort ordre = PatientLectureAdaptateur.ordre(new Tri<>(ChampTriPatient.CREATION, true));

        // Assert
        assertThat(ordre).containsExactly(Sort.Order.desc("creeLe"), Sort.Order.desc("id"));
    }

    @Test
    void doitTraduireLeTriParNaissance() {
        // Act
        Sort ordre = PatientLectureAdaptateur.ordre(new Tri<>(ChampTriPatient.DATE_NAISSANCE, false));

        // Assert
        assertThat(ordre).containsExactly(Sort.Order.asc("dateNaissance"), Sort.Order.asc("id"));
    }
}
