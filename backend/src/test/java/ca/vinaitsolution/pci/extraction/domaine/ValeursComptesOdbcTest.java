package ca.vinaitsolution.pci.extraction.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.extraction.domaine.exception.CompteOdbcIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.exception.PlafondComptesOdbcAtteint;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.PermissionExtraction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Valeurs des comptes ODBC (ST-74, ADR 0064). */
class ValeursComptesOdbcTest {

    private static final NomCompteOdbc NOM = new NomCompteOdbc("odbc_0123456789abcdef");

    @Test
    void doitAccepterUnNomAuMotifFixe() {
        // Act
        NomCompteOdbc nom = new NomCompteOdbc("odbc_0123456789abcdef");

        // Assert
        assertThat(nom.valeur()).isEqualTo("odbc_0123456789abcdef");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"pci_application", "odbc_0123456789ABCDEF", "odbc_0123456789abcde", "odbc_0123456789abcdef0",
            "odbc_0123456789abcdeg", " odbc_0123456789abcdef"})
    void doitRefuserUnNomHorsDuMotif(String nom) {
        // Act & Assert
        assertThatThrownBy(() -> new NomCompteOdbc(nom)).isInstanceOfSatisfying(ValidationEchouee.class,
                erreur -> assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("nom", NomCompteOdbc.INVALIDE)));
    }

    @Test
    void doitMasquerLeMotDePasseDansSaRepresentation() {
        // Act
        String texte = new MotDePasseOdbc("secret-tres-confidentiel").toString();

        // Assert
        assertThat(texte).doesNotContain("secret-tres-confidentiel").contains("***");
    }

    @Test
    void doitRefuserUnMotDePasseAbsent() {
        // Act & Assert
        assertThatThrownBy(() -> new MotDePasseOdbc(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void doitComposerUnCompteComplet() {
        // Act
        CompteOdbc compte = new CompteOdbc(NOM, new LibelleCle("Power BI"), new Acteur("pilote-1"));

        // Assert
        assertThat(compte.nom()).isEqualTo(NOM);
    }

    @Test
    void doitRefuserUnCompteSansNom() {
        // Act & Assert
        assertThatThrownBy(() -> new CompteOdbc(null, new LibelleCle("Power BI"), new Acteur("pilote-1")))
                .isInstanceOf(NullPointerException.class).hasMessage("nom");
    }

    @Test
    void doitRefuserUnCompteSansLibelle() {
        // Act & Assert
        assertThatThrownBy(() -> new CompteOdbc(NOM, null, new Acteur("pilote-1"))).isInstanceOf(NullPointerException.class)
                .hasMessage("libelle");
    }

    @Test
    void doitRefuserUnCompteSansAuteur() {
        // Act & Assert
        assertThatThrownBy(() -> new CompteOdbc(NOM, new LibelleCle("Power BI"), null)).isInstanceOf(NullPointerException.class)
                .hasMessage("creePar");
    }

    @Test
    void doitCoderLesRefusDesComptesOdbc() {
        // Act
        String introuvable = new CompteOdbcIntrouvable().code();

        // Assert
        assertThat(introuvable).isEqualTo("extraction.compte-odbc-introuvable");
        assertThat(new PlafondComptesOdbcAtteint().code()).isEqualTo("extraction.plafond-comptes-odbc");
    }

    @Test
    void doitReserverLaGestionOdbcAUnePermissionDistincte() {
        // Act
        String code = PermissionExtraction.GERER_ODBC.code();

        // Assert
        assertThat(code).isEqualTo("extraction.odbc.gerer").isNotEqualTo(PermissionExtraction.UTILISER.code());
    }
}
