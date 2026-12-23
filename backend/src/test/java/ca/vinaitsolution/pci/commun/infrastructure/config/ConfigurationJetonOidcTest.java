package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.FournisseursIdentite;
import ca.vinaitsolution.pci.commun.application.vue.FournisseurIdentiteVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.proprietes.ProprietesEmetteurPlateforme;
import ca.vinaitsolution.pci.support.FournisseurOidcEssai;
import ca.vinaitsolution.pci.support.RegistreLocatairesFixe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Décodeur hors développement : audience exigée au démarrage, refus contrôlé (ADR 0036). */
class ConfigurationJetonOidcTest {

    private static final DecodeurFournisseursDoublure AUCUN = new DecodeurFournisseursDoublure();

    /** Aucun fournisseur de tenant. */
    static final class DecodeurFournisseursDoublure implements FournisseursIdentite {

        @Override
        public Optional<FournisseurIdentiteVue> actifParEmetteur(String emetteur) {
            return Optional.empty();
        }

        @Override
        public Optional<FournisseurIdentiteVue> actifDuLocataire(LocataireId locataire) {
            return Optional.empty();
        }
    }

    private final FournisseurOidcEssai essai = new FournisseurOidcEssai();

    @AfterEach
    void arreter() {
        essai.close();
    }

    private static JwtDecoder decodeur(ProprietesEmetteurPlateforme plateforme) {
        ConfigurationJetonOidc configuration = new ConfigurationJetonOidc();
        return configuration.decodeurJeton(plateforme, configuration.tenantsOidc(AUCUN, (tenant, identite) -> Optional.empty(),
                new RegistreLocatairesFixe(Set.of()), cle -> Optional.empty()));
    }

    @Test
    void doitRefuserUnJetonQuiNEstPasSigneParLeFournisseur() {
        // Arrange
        JwtDecoder decodeur = decodeur(new ProprietesEmetteurPlateforme("https://idp.invalid/", "https://idp.invalid/jwks", "pci-api", null));

        // Act & Assert
        assertThatExceptionOfType(BadJwtException.class).isThrownBy(() -> decodeur.decode("pas.un.jeton"));
    }

    @Test
    void doitRefuserSansErreurQuandLesClesSontInjoignables() {
        // Arrange
        JwtDecoder decodeur = decodeur(new ProprietesEmetteurPlateforme("https://idp.invalid/", "http://127.0.0.1:1/jwks", "pci-api", "sub"));
        String jeton = essai.signer(essai.personne("x"));

        // Act & Assert
        assertThatExceptionOfType(BadJwtException.class).isThrownBy(() -> decodeur.decode(jeton));
    }

    @Test
    void doitAccepterUnJetonDePlateformeSigneEtDestineALApi() {
        // Arrange
        JwtDecoder decodeur = decodeur(new ProprietesEmetteurPlateforme(essai.emetteur(), essai.adresseCles(), FournisseurOidcEssai.AUDIENCE,
                "sub"));
        String jeton = essai.signer(essai.personne("x").claim("portee", "plateforme"));

        // Act
        Jwt decode = decodeur.decode(jeton);

        // Assert
        assertThat(decode.getSubject()).isEqualTo("paire-x");
    }

    @Test
    void doitRefuserUnJetonSigneDestineAUneAutreAudience() {
        // Arrange
        JwtDecoder decodeur = decodeur(new ProprietesEmetteurPlateforme(essai.emetteur(), essai.adresseCles(), "pci-api", "sub"));
        String jeton = essai.signer(essai.personne("x").claim("portee", "plateforme"));

        // Act & Assert
        assertThatExceptionOfType(BadJwtException.class).isThrownBy(() -> decodeur.decode(jeton));
    }

    @Test
    void doitRefuserDeDemarrerSansAudience() {
        // Arrange
        ProprietesEmetteurPlateforme sansAudience = new ProprietesEmetteurPlateforme("https://idp.invalid/", "https://idp.invalid/jwks", "", "sub");

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> decodeur(sansAudience));
    }
}
