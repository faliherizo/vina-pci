package ca.vinaitsolution.pci.identiteoidc.application.commande.gestionnaire;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.service.FonctionEmpreinte;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.ParametresDefi;
import ca.vinaitsolution.pci.identiteoidc.domaine.service.ServiceDefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.Verdict;
import ca.vinaitsolution.pci.identiteoidc.doublure.HorlogeReglable;
import ca.vinaitsolution.pci.identiteoidc.doublure.RegistreDefiMemoire;
import ca.vinaitsolution.pci.identiteoidc.doublure.SourceAleatoireScriptee;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class GardeAntiRobotTest {

    private final RegistreDefiMemoire registre = new RegistreDefiMemoire();
    private final ServiceDefiAntiRobot service = new ServiceDefiAntiRobot(new ParametresDefi(2_000, Duration.ofSeconds(60)),
        new HorlogeReglable(), new SourceAleatoireScriptee(1_234, 567), FonctionEmpreinte.sha256());
    private final GardeAntiRobot garde = new GardeAntiRobot(service, registre);

    @Test
    void doitConserverLeDefiPresente() {
        // Arrange
        // Act
        DefiAntiRobot presente = garde.presenter();

        // Assert
        assertThat(registre.retirer()).contains(presente);
    }

    @Test
    void doitAccepterLaSolutionDuDefiPresente() {
        // Arrange
        garde.presenter();

        // Act
        Verdict verdict = garde.controler("1234");

        // Assert
        assertThat(verdict).isEqualTo(Verdict.ACCEPTE);
    }

    @Test
    void doitRefuserLaMemeSolutionSoumiseDeuxFois() {
        // Arrange
        garde.presenter();
        garde.controler("1234");

        // Act
        Verdict rejeu = garde.controler("1234");

        // Assert
        assertThat(rejeu).isEqualTo(Verdict.DEFI_INCONNU);
    }

    @Test
    void doitConsommerLeDefiMemeQuandLaReponseEstFausse() {
        // Arrange
        garde.presenter();
        garde.controler("9");

        // Act
        Verdict secondEssai = garde.controler("1234");

        // Assert
        assertThat(secondEssai).isEqualTo(Verdict.DEFI_INCONNU);
    }

    @Test
    void doitNAccepterQueLaSolutionDuDernierDefiPresente() {
        // Arrange
        garde.presenter();
        garde.presenter();

        // Act
        Verdict ancienneSolution = garde.controler("1234");

        // Assert
        assertThat(ancienneSolution).isEqualTo(Verdict.REPONSE_FAUSSE);
    }

    @Test
    void doitExigerServiceEtRegistre() {
        // Arrange
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new GardeAntiRobot(null, registre));
        assertThatNullPointerException().isThrownBy(() -> new GardeAntiRobot(service, null));
    }
}
