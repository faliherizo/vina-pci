package ca.vinaitsolution.pci.commun.infrastructure.securite;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Routes ouvertes à toute session d'un tenant : la console de l'éditeur (jeton sans tenant) et une autre authentification sont refusées. */
class SessionDeTenantTest {

    private static Authentication jeton(String revendication) {
        Jwt jwt = Jwt.withTokenValue("jeton").header("alg", "none").subject("conseillere").claim(revendication, "valeur").build();
        return new JwtAuthenticationToken(jwt, List.of());
    }

    @Test
    void doitAccorderUneSessionDeTenant() {
        // Arrange
        Authentication session = jeton("locataire");

        // Act
        AuthorizationDecision decision = SessionDeTenant.decider(() -> session, null);

        // Assert
        assertThat(decision.isGranted()).isTrue();
    }

    @Test
    void doitRefuserUneSessionDeLaConsoleSansTenant() {
        // Arrange
        Authentication console = jeton("portee");

        // Act
        AuthorizationDecision decision = SessionDeTenant.decider(() -> console, null);

        // Assert
        assertThat(decision.isGranted()).isFalse();
    }

    @Test
    void doitRefuserUneAuthentificationQuiNEstPasUnJeton() {
        // Arrange
        Authentication autre = new TestingAuthenticationToken("conseillere", "secret");

        // Act
        AuthorizationDecision decision = SessionDeTenant.decider(() -> autre, null);

        // Assert
        assertThat(decision.isGranted()).isFalse();
    }
}
