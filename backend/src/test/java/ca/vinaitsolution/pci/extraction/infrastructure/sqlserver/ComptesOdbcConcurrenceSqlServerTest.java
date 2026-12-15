package ca.vinaitsolution.pci.extraction.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Gestes concurrents sur les comptes ODBC d'un même tenant (constaté par les E2E de ST-77 sur SQL Server) : les procédures créent et
 * suppriment des utilisateurs de la base ; plusieurs pilotes, ou plusieurs onglets, ne doivent jamais se voir refuser un geste par un
 * interblocage.
 */
class ComptesOdbcConcurrenceSqlServerTest extends IntegrationSqlServer {

    private static final int GESTES = 6;
    private static final MotDePasseOdbc MOT_DE_PASSE = new MotDePasseOdbc("Mot-de-passe-concurrent-0003-ODBC");

    @Autowired
    private ComptesOdbc comptes;

    @Autowired
    private ComptesOdbcLecture lecture;

    @Test
    void doitCreerPuisRevoquerEnParalleleSansInterblocage() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        List<NomCompteOdbc> noms = IntStream.range(0, GESTES).mapToObj(rang -> nouveauNom()).toList();

        // Act
        List<Throwable> echecs = noms.stream().map(nom -> CompletableFuture.runAsync(() -> creerPuisRevoquer(locataire, nom)))
                .toList().stream().map(geste -> geste.handle((resultat, echec) -> echec).join()).filter(echec -> echec != null).toList();

        // Assert
        assertThat(echecs).isEmpty();
        assertThat(lecture.actifs(locataire)).isEmpty();
    }

    private void creerPuisRevoquer(LocataireId locataire, NomCompteOdbc nom) {
        comptes.creer(locataire, new CompteOdbc(nom, new LibelleCle("Excel"), new Acteur("pilote-1")), MOT_DE_PASSE);
        comptes.revoquer(locataire, nom);
    }

    private static NomCompteOdbc nouveauNom() {
        byte[] octets = new byte[8];
        ThreadLocalRandom.current().nextBytes(octets);
        return new NomCompteOdbc("odbc_" + HexFormat.of().formatHex(octets));
    }
}
