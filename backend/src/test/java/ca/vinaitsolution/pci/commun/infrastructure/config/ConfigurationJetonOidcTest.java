package ca.vinaitsolution.pci.commun.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ConfigurationJetonOidcTest {

    @Test
    void doitRefuserUnJetonQuiNEstPasSigneParLeFournisseur() {
        // Arrange
        JwtDecoder decodeur = new ConfigurationJetonOidc().decodeurJeton("https://idp.invalid/",
                "https://idp.invalid/jwks");

        // Act & Assert
        assertThatExceptionOfType(JwtException.class).isThrownBy(() -> decodeur.decode("pas.un.jeton"));
    }
}
