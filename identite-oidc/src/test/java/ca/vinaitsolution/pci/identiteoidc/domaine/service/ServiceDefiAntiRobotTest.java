package ca.vinaitsolution.pci.identiteoidc.domaine.service;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.ParametresDefi;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.Verdict;
import ca.vinaitsolution.pci.identiteoidc.doublure.HorlogeReglable;
import ca.vinaitsolution.pci.identiteoidc.doublure.SourceAleatoireScriptee;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class ServiceDefiAntiRobotTest {

    private static final int BORNE = 5_000;
    private static final int SECRET = 4_242;

    private final HorlogeReglable horloge = new HorlogeReglable();
    private final SourceAleatoireScriptee aleatoire = new SourceAleatoireScriptee(SECRET);
    private final ServiceDefiAntiRobot service = new ServiceDefiAntiRobot(
        new ParametresDefi(BORNE, Duration.ofSeconds(600)), horloge, aleatoire, FonctionEmpreinte.sha256());

    @Test
    void doitEmettreUnDefiDontLEmpreinteEstCelleDuSelEtDuNombreSecret() {
        // Arrange
        String selAttendu = "01".repeat(ServiceDefiAntiRobot.OCTETS_DE_SEL);

        // Act
        DefiAntiRobot defi = service.emettre();

        // Assert
        assertThat(defi.sel()).isEqualTo(selAttendu);
        assertThat(defi.empreinte()).isEqualTo(FonctionEmpreinte.sha256().calculer(selAttendu + SECRET));
        assertThat(defi.borne()).isEqualTo(BORNE);
        assertThat(defi.echeance()).isEqualTo(HorlogeReglable.DEPART.plusSeconds(600));
    }

    @Test
    void doitTirerLeNombreSecretJusqueALaBorneComprise() {
        // Arrange
        // Act
        service.emettre();

        // Assert
        assertThat(aleatoire.derniereBorneExclue()).isEqualTo(BORNE + 1);
    }

    @Test
    void doitAccepterLaBonneReponse() {
        // Arrange
        DefiAntiRobot defi = service.emettre();

        // Act
        Verdict verdict = service.verifier(Optional.of(defi), Integer.toString(SECRET));

        // Assert
        assertThat(verdict).isEqualTo(Verdict.ACCEPTE);
        assertThat(verdict.estAccepte()).isTrue();
    }

    @Test
    void doitAccepterLaBonneReponseEntoureeDEspaces() {
        // Arrange
        DefiAntiRobot defi = service.emettre();

        // Act
        Verdict verdict = service.verifier(Optional.of(defi), " " + SECRET + " ");

        // Assert
        assertThat(verdict).isEqualTo(Verdict.ACCEPTE);
    }

    @Test
    void doitAccepterJusquALEcheanceComprise() {
        // Arrange
        DefiAntiRobot defi = service.emettre();
        horloge.avancer(Duration.ofSeconds(600));

        // Act
        Verdict verdict = service.verifier(Optional.of(defi), Integer.toString(SECRET));

        // Assert
        assertThat(verdict).isEqualTo(Verdict.ACCEPTE);
    }

    @Test
    void doitRefuserUnDefiEchu() {
        // Arrange
        DefiAntiRobot defi = service.emettre();
        horloge.avancer(Duration.ofSeconds(601));

        // Act
        Verdict verdict = service.verifier(Optional.of(defi), Integer.toString(SECRET));

        // Assert
        assertThat(verdict).isEqualTo(Verdict.DEFI_ECHU);
        assertThat(verdict.estAccepte()).isFalse();
    }

    @Test
    void doitRefuserUneReponseFausse() {
        // Arrange
        DefiAntiRobot defi = service.emettre();

        // Act
        Verdict verdict = service.verifier(Optional.of(defi), Integer.toString(SECRET + 1));

        // Assert
        assertThat(verdict).isEqualTo(Verdict.REPONSE_FAUSSE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-4242", "4242a", "0x10", "12345678901", "4 242"})
    void doitRefuserUneReponseQuiNEstPasUnNombreDecimal(String reponse) {
        // Arrange
        DefiAntiRobot defi = service.emettre();

        // Act
        Verdict verdict = service.verifier(Optional.of(defi), reponse);

        // Assert
        assertThat(verdict).isEqualTo(Verdict.REPONSE_FAUSSE);
    }

    @Test
    void doitRefuserUnNombreAuDelaDeLaBorneMemeSiSonEmpreinteConvenait() {
        // Arrange
        String sel = "ab";
        int horsBorne = BORNE + 1;
        DefiAntiRobot defi = new DefiAntiRobot(sel, FonctionEmpreinte.sha256().calculer(sel + horsBorne), BORNE,
            HorlogeReglable.DEPART.plusSeconds(60));

        // Act
        Verdict verdict = service.verifier(Optional.of(defi), Integer.toString(horsBorne));

        // Assert
        assertThat(verdict).isEqualTo(Verdict.REPONSE_FAUSSE);
    }

    @Test
    void doitAccepterLeNombreEgalALaBorne() {
        // Arrange
        String sel = "ab";
        DefiAntiRobot defi = new DefiAntiRobot(sel, FonctionEmpreinte.sha256().calculer(sel + BORNE), BORNE,
            HorlogeReglable.DEPART.plusSeconds(60));

        // Act
        Verdict verdict = service.verifier(Optional.of(defi), Integer.toString(BORNE));

        // Assert
        assertThat(verdict).isEqualTo(Verdict.ACCEPTE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void doitSignalerUneReponseVide(String reponse) {
        // Arrange
        DefiAntiRobot defi = service.emettre();

        // Act
        Verdict verdict = service.verifier(Optional.of(defi), reponse);

        // Assert
        assertThat(verdict).isEqualTo(Verdict.REPONSE_ABSENTE);
    }

    @Test
    void doitSignalerUneReponseAbsenteAvantLAbsenceDeDefi() {
        // Arrange
        // Act
        Verdict verdict = service.verifier(Optional.empty(), null);

        // Assert
        assertThat(verdict).isEqualTo(Verdict.REPONSE_ABSENTE);
    }

    @Test
    void doitRefuserUneReponseSansDefiEnAttente() {
        // Arrange
        // Act
        Verdict verdict = service.verifier(Optional.empty(), Integer.toString(SECRET));

        // Assert
        assertThat(verdict).isEqualTo(Verdict.DEFI_INCONNU);
    }

    @Test
    void doitExigerChaqueCollaborateur() {
        // Arrange
        ParametresDefi parametres = ParametresDefi.parDefaut();
        FonctionEmpreinte empreinte = FonctionEmpreinte.sha256();

        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new ServiceDefiAntiRobot(null, horloge, aleatoire, empreinte));
        assertThatNullPointerException().isThrownBy(() -> new ServiceDefiAntiRobot(parametres, null, aleatoire, empreinte));
        assertThatNullPointerException().isThrownBy(() -> new ServiceDefiAntiRobot(parametres, horloge, null, empreinte));
        assertThatNullPointerException().isThrownBy(() -> new ServiceDefiAntiRobot(parametres, horloge, aleatoire, null));
    }
}
