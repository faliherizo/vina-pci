package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.Verdict;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class MessagesDefiTest {

    @ParameterizedTest
    @CsvSource({
        "REPONSE_ABSENTE, defiAntiRobotManquant",
        "DEFI_ECHU, defiAntiRobotEchu",
        "DEFI_INCONNU, defiAntiRobotRefuse",
        "REPONSE_FAUSSE, defiAntiRobotRefuse",
        "ACCEPTE, defiAntiRobotRefuse"
    })
    void doitAssocierAChaqueVerdictLeMessageQuiDitQuoiFaire(Verdict verdict, String cle) {
        // Arrange
        // Act
        String obtenue = MessagesDefi.cle(verdict);

        // Assert
        assertThat(obtenue).isEqualTo(cle);
    }
}
