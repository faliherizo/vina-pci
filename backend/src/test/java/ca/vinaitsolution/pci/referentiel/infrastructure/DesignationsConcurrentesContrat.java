package ca.vinaitsolution.pci.referentiel.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.RejeuInterblocage;
import ca.vinaitsolution.pci.referentiel.doublure.CatalogueFabrique;
import ca.vinaitsolution.pci.referentiel.doublure.DesignationsContrat;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Catalogue;
import ca.vinaitsolution.pci.referentiel.domaine.entite.DesignationCatalogue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Désignations concurrentes du même rôle, sur les moteurs réels seulement (la doublure n'est pas partagée entre fils). Constat de
 * l'E2E complet sur SQL Server du 17 décembre 2026 : deux premières désignations simultanées inséraient chacune la ligne, la seconde
 * violait la clé primaire et la requête finissait en erreur 500. Chaque désignation passe par la frontière de rejeu, comme sous
 * son gestionnaire (ADR 0068) : la perdante est rejouée et trouve alors la ligne à mettre à jour.
 */
public interface DesignationsConcurrentesContrat extends DesignationsContrat {

    int SIMULTANEES = 8;
    RejeuInterblocage FRONTIERE = new RejeuInterblocage();

    @Test
    default void doitAccepterDesDesignationsSimultaneesDuMemeRole() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Catalogue catalogue = CatalogueFabrique.catalogue(locataire, "sexe-concurrent");
        catalogues().ajouter(catalogue);
        DesignationCatalogue designation = new DesignationCatalogue(locataire, SEXE, catalogue.id());

        // Act
        List<Throwable> echecs = enregistrerEnParallele(designation);

        // Assert
        assertThat(echecs).isEmpty();
        assertThat(designations().charger(locataire, SEXE)).get().extracting(DesignationCatalogue::catalogue).isEqualTo(catalogue.id());
    }

    private List<Throwable> enregistrerEnParallele(DesignationCatalogue designation) {
        List<CompletableFuture<Void>> gestes = IntStream.range(0, SIMULTANEES)
                .mapToObj(rang -> CompletableFuture.runAsync(() -> enregistrerALaFrontiere(designation))).toList();
        return gestes.stream().map(DesignationsConcurrentesContrat::echec).flatMap(Optional::stream).toList();
    }

    private void enregistrerALaFrontiere(DesignationCatalogue designation) {
        FRONTIERE.rejouer(() -> {
            designations().enregistrer(designation);
            return designation;
        });
    }

    private static Optional<Throwable> echec(CompletableFuture<Void> geste) {
        try {
            geste.join();
            return Optional.empty();
        } catch (CompletionException erreur) {
            return Optional.of(erreur.getCause());
        }
    }
}
