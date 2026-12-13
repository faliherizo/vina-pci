package ca.vinaitsolution.pci.identiteoidc.infrastructure.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.keycloak.representations.idm.AuthenticationExecutionExportRepresentation;
import org.keycloak.representations.idm.AuthenticationFlowRepresentation;
import org.keycloak.representations.idm.RealmRepresentation;
import org.keycloak.util.JsonSerialization;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ST-73 (addenda 05, CA-1) : chaque royaume versionné exige le second facteur TOTP après le formulaire anti-robot.
 * Un royaume importé sans cette étape ouvrirait une session sur le seul mot de passe.
 */
class RoyaumesVersionnesTest {

    private static final String FLUX_FORMULAIRES = "pci-navigateur formulaires";

    @ParameterizedTest
    @ValueSource(strings = {
        "../docker/keycloak/pci-demo-realm.json",
        "../deploiement/ovh/keycloak/pci-demo-realm.json",
        "../deploiement/ovh/keycloak/pci-plateforme-realm.json",
        "src/test/resources/royaume-integration.json"
    })
    void doitExigerLeSecondFacteurApresLeFormulaireAntiRobot(String fichier) throws IOException {
        // Arrange
        RealmRepresentation royaume = lire(fichier);

        // Act
        List<AuthenticationExecutionExportRepresentation> executions = executionsDesFormulaires(royaume);

        // Assert
        assertThat(executions).extracting(AuthenticationExecutionExportRepresentation::getAuthenticator)
            .containsExactly("pci-formulaire-connexion-anti-robot", "auth-otp-form");
        assertThat(executions).extracting(AuthenticationExecutionExportRepresentation::getRequirement)
            .containsOnly("REQUIRED");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "../docker/keycloak/pci-demo-realm.json",
        "../deploiement/ovh/keycloak/pci-demo-realm.json",
        "../deploiement/ovh/keycloak/pci-plateforme-realm.json",
        "src/test/resources/royaume-integration.json"
    })
    void doitAppliquerLaPolitiqueTotpDesApplicationsDAuthentification(String fichier) throws IOException {
        // Arrange
        RealmRepresentation royaume = lire(fichier);

        // Act
        String type = royaume.getOtpPolicyType();

        // Assert
        assertThat(type).isEqualTo("totp");
        assertThat(royaume.getOtpPolicyAlgorithm()).isEqualTo("HmacSHA1");
        assertThat(royaume.getOtpPolicyDigits()).isEqualTo(6);
        assertThat(royaume.getOtpPolicyPeriod()).isEqualTo(30);
        assertThat(royaume.getOtpPolicyLookAheadWindow()).isEqualTo(1);
        assertThat(royaume.isOtpPolicyCodeReusable()).isFalse();
    }

    private static RealmRepresentation lire(String fichier) throws IOException {
        try (InputStream flux = Files.newInputStream(Path.of(fichier))) {
            return JsonSerialization.readValue(flux, RealmRepresentation.class);
        }
    }

    private static List<AuthenticationExecutionExportRepresentation> executionsDesFormulaires(RealmRepresentation royaume) {
        AuthenticationFlowRepresentation flux = royaume.getAuthenticationFlows().stream()
            .filter(candidat -> FLUX_FORMULAIRES.equals(candidat.getAlias()))
            .findFirst()
            .orElseThrow();
        return flux.getAuthenticationExecutions();
    }
}
