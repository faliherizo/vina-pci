package ca.vinaitsolution.pci.identiteoidc.infrastructure.config;

import ca.vinaitsolution.pci.identiteoidc.application.commande.gestionnaire.GardeAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.ParametresDefi;
import ca.vinaitsolution.pci.identiteoidc.domaine.exception.ParametresDefiInvalidesException;
import ca.vinaitsolution.pci.identiteoidc.doublure.HorlogeReglable;
import ca.vinaitsolution.pci.identiteoidc.doublure.SessionAuthentificationEnMemoire;
import ca.vinaitsolution.pci.identiteoidc.doublure.SourceAleatoireScriptee;

import ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur.RegistreDefiNotesSession;

import org.junit.jupiter.api.Test;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.models.AuthenticatorConfigModel;
import org.keycloak.sessions.AuthenticationSessionModel;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FabriqueGardeKeycloakTest {

    private final HorlogeReglable horloge = new HorlogeReglable();
    private final AuthenticationSessionModel session = SessionAuthentificationEnMemoire.creer();
    private final AuthenticationFlowContext contexte = mock(AuthenticationFlowContext.class);
    private final FabriqueGardeKeycloak fabrique = new FabriqueGardeKeycloak(horloge, new SourceAleatoireScriptee(7));

    @Test
    void doitConserverLeDefiDansLaSessionDAuthentificationDuContexte() {
        // Arrange
        when(contexte.getAuthenticationSession()).thenReturn(session);
        GardeAntiRobot garde = fabrique.pour(contexte);

        // Act
        DefiAntiRobot defi = garde.presenter();

        // Assert
        assertThat(session.getAuthNote(RegistreDefiNotesSession.NOTE_SEL)).isEqualTo(defi.sel());
        assertThat(defi.borne()).isEqualTo(ParametresDefi.BORNE_PAR_DEFAUT);
        assertThat(defi.echeance()).isEqualTo(HorlogeReglable.DEPART.plusSeconds(ParametresDefi.VALIDITE_PAR_DEFAUT_SECONDES));
    }

    @Test
    void doitAppliquerLaConfigurationDeLExecution() {
        // Arrange
        AuthenticatorConfigModel configuration = new AuthenticatorConfigModel();
        configuration.setConfig(Map.of(FabriqueGardeKeycloak.REGLAGE_BORNE, "250000", FabriqueGardeKeycloak.REGLAGE_VALIDITE, "120"));

        // Act
        ParametresDefi parametres = FabriqueGardeKeycloak.parametres(configuration);

        // Assert
        assertThat(parametres).isEqualTo(new ParametresDefi(250_000, Duration.ofSeconds(120)));
    }

    @Test
    void doitPrendreLesDefautsSansConfigurationOuSansReglages() {
        // Arrange
        AuthenticatorConfigModel sansReglages = new AuthenticatorConfigModel();
        AuthenticatorConfigModel reglagesNuls = new AuthenticatorConfigModel();
        reglagesNuls.setConfig(null);

        // Act
        ParametresDefi sansConfiguration = FabriqueGardeKeycloak.parametres(null);
        ParametresDefi configurationVide = FabriqueGardeKeycloak.parametres(sansReglages);
        ParametresDefi configurationNulle = FabriqueGardeKeycloak.parametres(reglagesNuls);

        // Assert
        assertThat(sansConfiguration).isEqualTo(ParametresDefi.parDefaut());
        assertThat(configurationVide).isEqualTo(ParametresDefi.parDefaut());
        assertThat(configurationNulle).isEqualTo(ParametresDefi.parDefaut());
    }

    @Test
    void doitSignalerUneConfigurationHorsLimites() {
        // Arrange
        AuthenticatorConfigModel configuration = new AuthenticatorConfigModel();
        configuration.setConfig(Map.of(FabriqueGardeKeycloak.REGLAGE_BORNE, "10"));
        when(contexte.getAuthenticatorConfig()).thenReturn(configuration);

        // Act & Assert
        assertThatExceptionOfType(ParametresDefiInvalidesException.class).isThrownBy(() -> fabrique.pour(contexte));
    }

    @Test
    void doitExigerHorlogeEtAleatoire() {
        // Arrange
        SourceAleatoireScriptee aleatoire = new SourceAleatoireScriptee();

        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new FabriqueGardeKeycloak(null, aleatoire));
        assertThatNullPointerException().isThrownBy(() -> new FabriqueGardeKeycloak(horloge, null));
    }
}
