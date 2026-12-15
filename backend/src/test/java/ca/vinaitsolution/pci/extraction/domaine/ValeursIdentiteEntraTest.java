package ca.vinaitsolution.pci.extraction.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraDejaRattachee;
import ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.exception.ModeCompteOdbcNonOffert;
import ca.vinaitsolution.pci.extraction.domaine.exception.RenouvellementSansMotDePasse;
import ca.vinaitsolution.pci.extraction.domaine.valeur.IdentiteEntra;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModesComptesOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Identité Entra rattachée et modes de compte ODBC offerts (ST-77, ADR 0064). */
class ValeursIdentiteEntraTest {

    @Test
    void doitAccepterUnNomDUtilisateurPrincipalEtLeRogner() {
        // Act
        IdentiteEntra identite = new IdentiteEntra("  prenom.nom-2_x@cisss-outaouais.gouv.qc.ca ");

        // Assert
        assertThat(identite.valeur()).isEqualTo("prenom.nom-2_x@cisss-outaouais.gouv.qc.ca");
        assertThat(identite.nom()).isEqualTo(new NomCompteOdbc("prenom.nom-2_x@cisss-outaouais.gouv.qc.ca"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "analyste", "analyste@organisme", "@organisme.ca", "analyste@.ca", "analyste@organisme.",
            "a@b@organisme.ca", "analyste]@organisme.ca", "ana lyste@organisme.ca", "analyste@organisme.ca; DROP USER x",
            "analyste'@organisme.ca", "anålyste@organisme.ca"})
    void doitRefuserUneIdentiteHorsMotifSurSonChamp(String identite) {
        // Act & Assert
        assertThatThrownBy(() -> new IdentiteEntra(identite)).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("identite", IdentiteEntra.INVALIDE)));
    }

    @Test
    void doitRefuserUneIdentiteDePlusDe128Caracteres() {
        // Arrange
        String longue = "a".repeat(IdentiteEntra.LONGUEUR_MAXIMALE - "@organisme.ca".length() + 1) + "@organisme.ca";

        // Act & Assert
        assertThatThrownBy(() -> new IdentiteEntra(longue)).isInstanceOf(ValidationEchouee.class);
    }

    @Test
    void doitAccepterUneIdentiteDe128Caracteres() {
        // Arrange
        String limite = "a".repeat(IdentiteEntra.LONGUEUR_MAXIMALE - "@organisme.ca".length()) + "@organisme.ca";

        // Act
        IdentiteEntra identite = new IdentiteEntra(limite);

        // Assert
        assertThat(identite.valeur()).hasSize(IdentiteEntra.LONGUEUR_MAXIMALE);
        assertThat(identite.nom().valeur()).isEqualTo(limite);
    }

    @Test
    void doitRefuserUnNomDeCompteEntraDePlusDe128Caracteres() {
        // Arrange
        String longue = "a".repeat(IdentiteEntra.LONGUEUR_MAXIMALE) + "@organisme.ca";

        // Act & Assert
        assertThatThrownBy(() -> new NomCompteOdbc(longue)).isInstanceOf(ValidationEchouee.class);
    }

    @Test
    void doitExigerUnModeOffert() {
        // Arrange
        ModesComptesOdbc entraSeul = new ModesComptesOdbc(Set.of(ModeCompteOdbc.ENTRA));

        // Act & Assert
        assertThatThrownBy(() -> entraSeul.exiger(ModeCompteOdbc.MOT_DE_PASSE)).isInstanceOf(ModeCompteOdbcNonOffert.class);
    }

    @Test
    void doitAdmettreUnModeOffertEtFigerLEnsemble() {
        // Arrange
        Set<ModeCompteOdbc> source = new HashSet<>(Set.of(ModeCompteOdbc.MOT_DE_PASSE));
        ModesComptesOdbc modes = new ModesComptesOdbc(source);
        source.add(ModeCompteOdbc.ENTRA);

        // Act
        modes.exiger(ModeCompteOdbc.MOT_DE_PASSE);

        // Assert
        assertThat(modes.offerts()).containsExactly(ModeCompteOdbc.MOT_DE_PASSE);
    }

    @Test
    void doitExigerAuMoinsUnMode() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new ModesComptesOdbc(Set.of()));
    }

    @Test
    void doitExigerUnEnsembleDeModes() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new ModesComptesOdbc(null));
    }

    @Test
    void doitPorterDesCodesStables() {
        // Act
        Set<String> codes = Set.of(new ModeCompteOdbcNonOffert().code(), new IdentiteEntraDejaRattachee().code(),
                new IdentiteEntraIntrouvable().code(), new RenouvellementSansMotDePasse().code());

        // Assert
        assertThat(codes).containsExactlyInAnyOrder("extraction.compte-odbc-mode-non-offert", "extraction.identite-entra-deja-rattachee",
                "extraction.identite-entra-introuvable", "extraction.compte-odbc-sans-mot-de-passe");
    }
}
