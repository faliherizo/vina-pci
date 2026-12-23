package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import org.junit.jupiter.api.Test;

import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des comptes ODBC (ST-74), exécuté contre la doublure et contre les procédures de gestion de PostgreSQL et de SQL Server (LSP). */
public interface ComptesOdbcContrat {

    Acteur PILOTE = new Acteur("pilote-1");
    MotDePasseOdbc MOT_DE_PASSE = new MotDePasseOdbc("Mot-de-passe-du-contrat-0001-ODBC");

    ComptesOdbc comptes();

    ComptesOdbcLecture lecture();

    @Test
    default void doitListerLeCompteCreeDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        NomCompteOdbc nom = nouveauNom();

        // Act
        comptes().creer(locataire, new CompteOdbc(nom, new LibelleCle("Power BI"), PILOTE), MOT_DE_PASSE);

        // Assert
        assertThat(lecture().actifs(locataire)).singleElement().satisfies(compte -> {
            assertThat(compte.nom()).isEqualTo(nom.valeur());
            assertThat(compte.libelle()).isEqualTo("Power BI");
            assertThat(compte.creePar()).isEqualTo(PILOTE.sujet());
            assertThat(compte.creeLe()).isNotNull();
            assertThat(compte.renouveleLe()).isEmpty();
            assertThat(compte.mode()).isEqualTo(ModeCompteOdbc.MOT_DE_PASSE);
        });
        assertThat(lecture().actifs(new LocataireId(UUID.randomUUID()))).isEmpty();
    }

    @Test
    default void doitReconnaitreUnCompteActifDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        NomCompteOdbc nom = nouveauNom();
        comptes().creer(locataire, new CompteOdbc(nom, new LibelleCle("Excel"), PILOTE), MOT_DE_PASSE);

        // Act
        Optional<CompteOdbcVue> actif = lecture().actif(locataire, nom);

        // Assert
        assertThat(actif).get().extracting(CompteOdbcVue::libelle).isEqualTo("Excel");
        assertThat(lecture().actif(new LocataireId(UUID.randomUUID()), nom)).isEmpty();
    }

    @Test
    default void doitListerDuPlusAncienAuPlusRecent() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        NomCompteOdbc premier = nouveauNom();
        NomCompteOdbc second = nouveauNom();
        comptes().creer(locataire, new CompteOdbc(premier, new LibelleCle("Premier"), PILOTE), MOT_DE_PASSE);
        comptes().creer(locataire, new CompteOdbc(second, new LibelleCle("Second"), PILOTE), MOT_DE_PASSE);

        // Act
        List<CompteOdbcVue> actifs = lecture().actifs(locataire);

        // Assert
        assertThat(actifs).extracting(CompteOdbcVue::nom).containsExactly(premier.valeur(), second.valeur());
    }

    @Test
    default void doitDaterLeRenouvellement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        NomCompteOdbc nom = nouveauNom();
        comptes().creer(locataire, new CompteOdbc(nom, new LibelleCle("Excel"), PILOTE), MOT_DE_PASSE);

        // Act
        comptes().renouveler(locataire, nom, new MotDePasseOdbc("Mot-de-passe-renouvele-0002-ODBC"));

        // Assert
        assertThat(lecture().actifs(locataire)).singleElement().satisfies(compte -> assertThat(compte.renouveleLe()).isPresent());
    }

    @Test
    default void doitRetirerLeCompteRevoqueDesActifs() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        NomCompteOdbc nom = nouveauNom();
        comptes().creer(locataire, new CompteOdbc(nom, new LibelleCle("Excel"), PILOTE), MOT_DE_PASSE);

        // Act
        comptes().revoquer(locataire, nom);

        // Assert
        assertThat(lecture().actifs(locataire)).isEmpty();
        assertThat(lecture().actif(locataire, nom)).isEmpty();
    }

    private static NomCompteOdbc nouveauNom() {
        byte[] octets = new byte[8];
        ThreadLocalRandom.current().nextBytes(octets);
        return new NomCompteOdbc("odbc_" + HexFormat.of().formatHex(octets));
    }
}
