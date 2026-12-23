package ca.vinaitsolution.pci.extraction.infrastructure;

import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.RemiseEnClair;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.RemiseScram;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.VerificateurScram;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.adaptateur.GenerateurCompteOdbcAdaptateur;
import ca.vinaitsolution.pci.extraction.infrastructure.proprietes.ProprietesOdbc;
import ca.vinaitsolution.pci.extraction.application.vue.PointAccesOdbcVue;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Random;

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
    void doitTirerANouveauUnMotDePasseDeMoinsDeTroisFamillesDeCaracteres() {
        // Arrange
        GenerateurCompteOdbcAdaptateur generateur = new GenerateurCompteOdbcAdaptateur(new AleaNulPuisFixe());

        // Act
        MotDePasseOdbc motDePasse = generateur.motDePasse();

        // Assert
        assertThat(motDePasse.valeur()).isEqualTo(Base64.getUrlEncoder().withoutPadding().encodeToString(AleaNulPuisFixe.SECOND));
    }

    @Test
    void doitGarderDesLePremierTirageUnMotDePasseDeTroisFamillesExactement() {
        // Arrange
        String troisFamilles = "Ab1" + "A".repeat(40);
        GenerateurCompteOdbcAdaptateur generateur = new GenerateurCompteOdbcAdaptateur(new AleaSuccessif(
                Base64.getUrlDecoder().decode(troisFamilles), AleaNulPuisFixe.SECOND));

        // Act
        MotDePasseOdbc motDePasse = generateur.motDePasse();

        // Assert
        assertThat(motDePasse.valeur()).isEqualTo(troisFamilles);
    }

    @Test
    void doitRemettreAPostgresqlUnVerificateurScramDeSelNeuf() {
        // Arrange
        RemiseScram remise = new RemiseScram(SCRAM);
        MotDePasseOdbc motDePasse = new MotDePasseOdbc("pencil");

        // Act
        String remis = remise.remettre(motDePasse);

        // Assert
        assertThat(remis).startsWith("SCRAM-SHA-256$4096:").doesNotContain("pencil").isNotEqualTo(remise.remettre(motDePasse));
    }

    @Test
    void doitRemettreASqlServerLeMotDePasseLuiMeme() {
        // Act
        String remis = new RemiseEnClair().remettre(new MotDePasseOdbc("pencil"));

        // Assert
        assertThat(remis).isEqualTo("pencil");
    }

    @Test
    void doitPublierLePointDAccesConfigure() {
        // Act
        PointAccesOdbcVue point = new ProprietesOdbc("bd.exemple.local", 5432, "pci", null).pointAcces();

        // Assert
        assertThat(point).isEqualTo(new PointAccesOdbcVue("bd.exemple.local", 5432, "pci"));
    }

    /** Premier tirage nul (« AAAA… », une seule famille), puis des octets donnant les quatre familles. */
    private static final class AleaNulPuisFixe extends Random {

        static final byte[] SECOND = second();
        private int tirages;

        @Override
        public void nextBytes(byte[] octets) {
            byte[] source = tirages++ == 0 ? new byte[octets.length] : SECOND;
            System.arraycopy(source, 0, octets, 0, octets.length);
        }

        private static byte[] second() {
            byte[] octets = new byte[32];
            Arrays.fill(octets, (byte) 0xFB);
            octets[0] = (byte) 0x04;
            octets[3] = (byte) 0x6B;
            return octets;
        }
    }

    /** Rend les tirages donnés dans l'ordre, puis répète le dernier. */
    private static final class AleaSuccessif extends Random {

        private final byte[][] tirages;
        private int rang;

        AleaSuccessif(byte[]... tirages) {
            this.tirages = tirages;
        }

        @Override
        public void nextBytes(byte[] octets) {
            byte[] source = tirages[Math.min(rang++, tirages.length - 1)];
            System.arraycopy(source, 0, octets, 0, octets.length);
        }
    }
}
