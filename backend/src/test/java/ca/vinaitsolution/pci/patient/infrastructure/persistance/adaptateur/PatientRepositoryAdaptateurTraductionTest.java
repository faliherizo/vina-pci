package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.patient.domaine.exception.IdentifiantDejaAttribue;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;

import static org.assertj.core.api.Assertions.assertThat;

/** Seule la violation de l'index des valeurs uniques devient « identifiant déjà attribué » ; les autres erreurs remontent intactes. */
class PatientRepositoryAdaptateurTraductionTest {

    @Test
    void doitTraduireLaViolationDeLIndexDesValeursUniques() {
        // Arrange
        RuntimeException erreur = new DataIntegrityViolationException("écriture",
                new DuplicateKeyException("duplicate key value violates unique constraint \"identifiant_patient_valeur_uk\""));

        // Act
        RuntimeException traduite = PatientRepositoryAdaptateur.traduire(erreur);

        // Assert
        assertThat(traduite).isInstanceOf(IdentifiantDejaAttribue.class);
    }

    @Test
    void doitLaisserIntacteLaViolationDUnAutreIndexUnique() {
        // Arrange
        RuntimeException erreur = new DuplicateKeyException("Cannot insert duplicate key row with unique index 'identifiant_patient_type_uk'");

        // Act
        RuntimeException traduite = PatientRepositoryAdaptateur.traduire(erreur);

        // Assert
        assertThat(traduite).isSameAs(erreur);
    }

    @Test
    void doitLaisserIntacteUneErreurQuiNEstPasUneViolationDUnicite() {
        // Arrange
        RuntimeException erreur = new IllegalStateException("identifiant_patient_valeur_uk");

        // Act
        RuntimeException traduite = PatientRepositoryAdaptateur.traduire(erreur);

        // Assert
        assertThat(traduite).isSameAs(erreur);
    }
}
