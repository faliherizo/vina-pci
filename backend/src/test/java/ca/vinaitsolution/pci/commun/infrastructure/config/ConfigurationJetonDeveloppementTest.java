package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.infrastructure.proprietes.ProprietesFournisseurOidc;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurParEmetteur;
import ca.vinaitsolution.pci.support.RegistreLocatairesFixe;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Décodeur local : jetons de démonstration seuls, ou aussi ceux du royaume configuré (ST-14). */
class ConfigurationJetonDeveloppementTest {

    private static final String SECRET = "secret-de-test-pci-non-confidentiel-de-32-octets";

    @Test
    void doitNAccepterQueLesJetonsDeDemonstrationSansRoyaume() {
        // Act
        JwtDecoder decodeur = new ConfigurationJetonDeveloppement().decodeurJeton(SECRET, new RegistreLocatairesFixe(Set.of()),
                new ProprietesFournisseurOidc(List.of(), null, null));

        // Assert
        assertThat(decodeur).isInstanceOf(NimbusJwtDecoder.class);
    }

    @Test
    void doitAiguillerParEmetteurAvecUnRoyaume() {
        // Act
        JwtDecoder decodeur = new ConfigurationJetonDeveloppement().decodeurJeton(SECRET, new RegistreLocatairesFixe(Set.of()),
                new ProprietesFournisseurOidc(List.of("http://localhost:5182/oidc/realms/pci-demo"), "http://k.invalid/certs",
                        "preferred_username"));

        // Assert
        assertThat(decodeur).isInstanceOf(DecodeurParEmetteur.class);
    }
}
