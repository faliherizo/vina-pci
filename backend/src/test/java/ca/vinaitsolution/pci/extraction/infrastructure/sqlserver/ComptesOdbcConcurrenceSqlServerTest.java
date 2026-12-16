package ca.vinaitsolution.pci.extraction.infrastructure.sqlserver;

import ca.vinaitsolution.pci.audit.application.requete.VerifierChaineRequete;
import ca.vinaitsolution.pci.audit.application.requete.gestionnaire.VerifierChaineGestionnaire;
import ca.vinaitsolution.pci.audit.application.vue.VerificationChaineVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.commande.CreerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.RevoquerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.CreerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.requete.ListerComptesOdbcRequete;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerComptesOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Gestes concurrents sur les comptes ODBC d'un même tenant (constaté par les E2E de ST-77 sur SQL Server) : les procédures créent et
 * suppriment des utilisateurs de la base ; plusieurs pilotes, ou plusieurs onglets, ne doivent jamais se voir refuser un geste par un
 * interblocage.
 */
class ComptesOdbcConcurrenceSqlServerTest extends IntegrationSqlServer {

    private static final int GESTES = 6;
    /** Sous le plafond de comptes actifs du tenant : chaque pilote crée puis révoque le sien. */
    private static final int PILOTES = 4;
    private static final int LECTURES = 8;
    private static final Acteur PILOTE = new Acteur("pilote-1");
    private static final MotDePasseOdbc MOT_DE_PASSE = new MotDePasseOdbc("Mot-de-passe-concurrent-0003-ODBC");

    @Autowired
    private ComptesOdbc comptes;

    @Autowired
    private ComptesOdbcLecture lecture;

    @Autowired
    private CreerCompteOdbcGestionnaire creation;

    @Autowired
    private RevoquerCompteOdbcGestionnaire revocation;

    @Autowired
    private ListerComptesOdbcGestionnaire liste;

    @Autowired
    private VerifierChaineGestionnaire chaine;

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

    /**
     * ADR 0068, constaté par l'E2E complet sur SQL Server : par l'API, la création est enveloppée de la transaction du journal de
     * configuration ; l'interblocage doit être rejoué là, journal compris, et la lecture d'un autre geste ne doit jamais échouer.
     */
    @Test
    void doitRejouerParLesGestionnairesSansJournaliserDeuxFoisNiFaireEchouerLesLectures() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        List<Runnable> gestes = Stream.concat(
                IntStream.range(0, PILOTES).mapToObj(rang -> (Runnable) () -> creerPuisRevoquerParLesGestionnaires(locataire)),
                IntStream.range(0, LECTURES).mapToObj(rang -> (Runnable) () -> liste.traiter(new ListerComptesOdbcRequete(locataire))))
                .toList();

        // Act
        List<Throwable> echecs = gestes.stream().map(CompletableFuture::runAsync).toList().stream()
                .map(geste -> geste.handle((resultat, echec) -> echec).join()).filter(echec -> echec != null).toList();

        // Assert
        assertThat(echecs).isEmpty();
        assertThat(lecture.actifs(locataire)).isEmpty();
        assertThat(chaine.traiter(new VerifierChaineRequete(locataire)))
                .contains(new VerificationChaineVue(true, 2L * PILOTES, Optional.empty()));
    }

    private void creerPuisRevoquerParLesGestionnaires(LocataireId locataire) {
        String nom = creation.traiter(new CreerCompteOdbcCommande(locataire, Optional.of("Excel"), PILOTE)).valeur();
        revocation.traiter(new RevoquerCompteOdbcCommande(locataire, new NomCompteOdbc(nom), PILOTE));
    }

    private void creerPuisRevoquer(LocataireId locataire, NomCompteOdbc nom) {
        comptes.creer(locataire, new CompteOdbc(nom, new LibelleCle("Excel"), PILOTE), MOT_DE_PASSE);
        comptes.revoquer(locataire, nom);
    }

    private static NomCompteOdbc nouveauNom() {
        byte[] octets = new byte[8];
        ThreadLocalRandom.current().nextBytes(octets);
        return new NomCompteOdbc("odbc_" + HexFormat.of().formatHex(octets));
    }
}
