package ca.vinaitsolution.pci.identiteoidc.infrastructure.config;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.ParametresDefi;

import ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur.FormulaireConnexionAntiRobot;

import org.junit.jupiter.api.Test;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.authentication.authenticators.browser.UsernamePasswordFormFactory;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.credential.PasswordCredentialModel;
import org.keycloak.provider.ProviderConfigProperty;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class FormulaireConnexionAntiRobotFactoryTest {

    private final FormulaireConnexionAntiRobotFactory fabrique = new FormulaireConnexionAntiRobotFactory();

    @Test
    void doitCreerLeFormulaireGarde() {
        // Arrange
        KeycloakSession session = mock(KeycloakSession.class);

        // Act
        Authenticator authentificateur = fabrique.create(session);

        // Assert
        assertThat(authentificateur).isInstanceOf(FormulaireConnexionAntiRobot.class);
    }

    @Test
    void doitSeDeclarerSousUnIdentifiantPropreEtDistinctDuFormulaireStandard() {
        // Arrange
        // Act
        String identifiant = fabrique.getId();

        // Assert
        assertThat(identifiant).isEqualTo("pci-formulaire-connexion-anti-robot").isNotEqualTo(UsernamePasswordFormFactory.PROVIDER_ID);
        assertThat(fabrique.getDisplayType()).contains("anti-bot");
        assertThat(fabrique.getHelpText()).contains("proof-of-work");
    }

    @Test
    void doitGarderLaCategorieEtLExigenceDuFormulaireStandard() {
        // Arrange
        // Act
        String categorie = fabrique.getReferenceCategory();

        // Assert
        assertThat(categorie).isEqualTo(PasswordCredentialModel.TYPE);
        assertThat(fabrique.getRequirementChoices()).containsExactly(AuthenticationExecutionModel.Requirement.REQUIRED);
    }

    @Test
    void doitProposerLaDifficulteEtLaValiditeEnConfiguration() {
        // Arrange
        // Act
        List<ProviderConfigProperty> reglages = fabrique.getConfigProperties();

        // Assert
        assertThat(fabrique.isConfigurable()).isTrue();
        assertThat(reglages).extracting(ProviderConfigProperty::getName)
            .containsExactly(FabriqueGardeKeycloak.REGLAGE_BORNE, FabriqueGardeKeycloak.REGLAGE_VALIDITE);
        assertThat(reglages).extracting(ProviderConfigProperty::getDefaultValue)
            .containsExactly(ParametresDefi.BORNE_PAR_DEFAUT, ParametresDefi.VALIDITE_PAR_DEFAUT_SECONDES);
        assertThat(reglages).extracting(ProviderConfigProperty::getType).containsOnly(ProviderConfigProperty.INTEGER_TYPE);
    }

    @Test
    void doitEtreDeclareeAuChargeurDeServicesDeKeycloak() throws IOException {
        // Arrange
        String declaration = "META-INF/services/" + AuthenticatorFactory.class.getName();

        // Act
        String contenu;
        try (InputStream flux = getClass().getClassLoader().getResourceAsStream(declaration)) {
            contenu = new String(flux.readAllBytes(), StandardCharsets.UTF_8);
        }

        // Assert
        assertThat(contenu.strip()).isEqualTo(FormulaireConnexionAntiRobotFactory.class.getName());
    }
}
