package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.support.RegistreLocatairesFixe;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ConfigurationJetonOidcTest {

    @Test
    void doitRefuserUnJetonQuiNEstPasSigneParLeFournisseur() {
        // Arrange
        JwtDecoder decodeur = new ConfigurationJetonOidc().decodeurJeton("https://idp.invalid/",
                "https://idp.invalid/jwks", "sub", new RegistreLocatairesFixe(Set.of()));

        // Act & Assert
        assertThatExceptionOfType(JwtException.class).isThrownBy(() -> decodeur.decode("pas.un.jeton"));
    }
}
