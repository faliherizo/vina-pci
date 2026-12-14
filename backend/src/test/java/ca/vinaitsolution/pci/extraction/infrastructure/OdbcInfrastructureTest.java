package ca.vinaitsolution.pci.extraction.infrastructure;

import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.VerificateurScram;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.adaptateur.GenerateurCompteOdbcAdaptateur;
import ca.vinaitsolution.pci.extraction.infrastructure.proprietes.ProprietesOdbc;
import ca.vinaitsolution.pci.extraction.application.vue.PointAccesOdbcVue;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Vérificateur SCRAM-SHA-256, générateur de comptes et point d'accès ODBC (ST-74). L'acceptation du vérificateur par PostgreSQL est
 * prouvée par {@link CompteOdbcIsolationTest} (connexion réelle).
 */
class OdbcInfrastructureTest {

    private static final VerificateurScram SCRAM = new VerificateurScram(VerificateurScram.PBKDF2);
    private static final byte[] SEL = "sel-fixe-16-octs".getBytes(StandardCharsets.US_ASCII);

    @Test
    void doitProduireUnVerificateurAuFormatDePostgresql() {
        // Act
        String verificateur = SCRAM.calculer("pencil", SEL);

        // Assert
        assertThat(verificateur).startsWith("SCRAM-SHA-256$4096:" + Base64.getEncoder().encodeToString(SEL) + "$")
                .matches("SCRAM-SHA-256\\$4096:[A-Za-z0-9+/]+=*\\$[A-Za-z0-9+/]{43}=:[A-Za-z0-9+/]{43}=").doesNotContain("pencil");
    }

    @Test
    void doitCalculerLeMemeVerificateurPourLeMemeSel() {
        // Act
        String verificateur = SCRAM.calculer("pencil", SEL);

        // Assert
        assertThat(verificateur).isEqualTo(SCRAM.calculer("pencil", SEL)).isNotEqualTo(SCRAM.calculer("pencil2", SEL));
    }

    @Test
    void doitSignalerUneDerivationIndisponible() {
        // Arrange
        VerificateurScram indisponible = new VerificateurScram("DerivationInconnue");

        // Act & Assert
        assertThatThrownBy(() -> indisponible.calculer("pencil", SEL)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("DerivationInconnue");
    }

    @Test
    void doitGenererUnNomConformeEtImprevisible() {
        // Arrange
        GenerateurCompteOdbcAdaptateur generateur = new GenerateurCompteOdbcAdaptateur();

        // Act
        NomCompteOdbc nom = generateur.nom();

        // Assert
        assertThat(nom.valeur()).matches("odbc_[0-9a-f]{16}").isNotEqualTo(generateur.nom().valeur());
    }

    @Test
    void doitGenererUnMotDePasseDe256BitsEnAscii() {
        // Arrange
        GenerateurCompteOdbcAdaptateur generateur = new GenerateurCompteOdbcAdaptateur();

        // Act
        MotDePasseOdbc motDePasse = generateur.motDePasse();

        // Assert
        assertThat(motDePasse.valeur()).matches("[A-Za-z0-9_-]{43}").isNotEqualTo(generateur.motDePasse().valeur());
    }

    @Test
    void doitPublierLePointDAccesConfigure() {
        // Act
        PointAccesOdbcVue point = new ProprietesOdbc("bd.exemple.local", 5432, "pci").pointAcces();

        // Assert
        assertThat(point).isEqualTo(new PointAccesOdbcVue("bd.exemple.local", 5432, "pci"));
    }
}
