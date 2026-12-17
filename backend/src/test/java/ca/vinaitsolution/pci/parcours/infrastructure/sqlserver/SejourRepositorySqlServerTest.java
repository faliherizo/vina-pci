package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.CodeSource;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ProfilAdmission;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.parcours.doublure.ParcoursFabrique;
import ca.vinaitsolution.pci.parcours.doublure.SejourRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat des séjours sur SQL Server (ST-70 d) : séjour, mouvements ordonnés et contexte clinique ; messages ADT concurrents
 * des établissements d'un même tenant sans interblocage (ADR 0068, mises à jour restreintes par le tenant).
 */
class SejourRepositorySqlServerTest extends IntegrationSqlServer implements SejourRepositoryContrat {

    private static final int ETABLISSEMENTS = 7;
    private static final int TRANSFERTS = 10;

    @Autowired
    private SejourRepository sejours;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Test
    void doitTransfererEnParalleleLesSejoursDeSeptEtablissementsSansInterblocage() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        List<Sejour> admis = admettreUnSejourParEtablissement(locataire);

        // Act
        List<Throwable> echecs = transfererEnParallele(admis);

        // Assert
        assertThat(echecs).isEmpty();
        assertThat(admis).allSatisfy(un -> assertThat(relire(un)).get()
                .extracting(relu -> relu.historique().mouvements().size()).isEqualTo(TRANSFERTS + 1));
    }

    private List<Sejour> admettreUnSejourParEtablissement(LocataireId locataire) {
        List<Sejour> admis = IntStream.range(0, ETABLISSEMENTS)
                .mapToObj(rang -> ParcoursFabrique.sejour(locataire, new InstallationRef(UUID.randomUUID()), "V-" + rang)).toList();
        admis.forEach(sejours::ajouter);
        return admis;
    }

    private List<Throwable> transfererEnParallele(List<Sejour> admis) {
        List<CompletableFuture<Void>> etablissements = admis.stream()
                .map(sejour -> CompletableFuture.runAsync(() -> transfererPlusieursFois(sejour))).toList();
        return etablissements.stream().map(SejourRepositorySqlServerTest::echec).flatMap(Optional::stream).toList();
    }

    /** Comme un A02 suivi d'un complément : le mouvement s'ajoute et la ligne du séjour est réécrite. */
    private void transfererPlusieursFois(Sejour admis) {
        for (int rang = 1; rang <= TRANSFERTS; rang++) {
            Sejour courant = relire(admis).orElseThrow();
            courant.transferer(new UniteRef(UUID.randomUUID()), ParcoursFabrique.ADMISSION.plusHours(rang));
            courant.fixerProfil(new ProfilAdmission(Optional.of(new CodeSource("CLINIBASE", "F")), Optional.of(rang)));
            sejours.mettreAJour(courant);
        }
    }

    private Optional<Sejour> relire(Sejour admis) {
        return sejours.parNumero(admis.locataire(), admis.contexte().installation(), admis.contexte().numero());
    }

    private static Optional<Throwable> echec(CompletableFuture<Void> etablissement) {
        try {
            etablissement.join();
            return Optional.empty();
        } catch (CompletionException erreur) {
            return Optional.of(erreur.getCause());
        }
    }
}
