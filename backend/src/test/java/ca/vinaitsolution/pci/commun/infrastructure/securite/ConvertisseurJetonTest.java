package ca.vinaitsolution.pci.commun.infrastructure.securite;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ConvertisseurJetonTest {

    private final ConvertisseurJeton convertisseur = new ConvertisseurJeton();

    @Test
    void doitFaireDesPermissionsLesAutoritesDeLAuthentification() {
        // Arrange
        Jwt jeton = jeton().claim("permissions", List.of("patient.lire", "patient.creer")).build();

        // Act
        AbstractAuthenticationToken authentification = convertisseur.convert(jeton);

        // Assert
        assertThat(authentification.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("patient.lire", "patient.creer");
        assertThat(authentification.getName()).isEqualTo("sujet");
    }

    @Test
    void doitNAccorderAucuneAutoriteSansPermission() {
        // Arrange
        Jwt jeton = jeton().claim("autre", "valeur").build();

        // Act
        AbstractAuthenticationToken authentification = convertisseur.convert(jeton);

        // Assert
        assertThat(authentification.getAuthorities()).isEmpty();
    }

    private static Jwt.Builder jeton() {
        return Jwt.withTokenValue("jeton").header("alg", "HS256").subject("sujet")
                .issuedAt(Instant.EPOCH).expiresAt(Instant.EPOCH.plusSeconds(60));
    }
}
