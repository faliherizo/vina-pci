package ca.vinaitsolution.pci.exposition.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du module exposition contre Spring Data JPA et PostgreSQL réel (ADR 0009) ; port publié à la surveillance. */
class ExpositionAdaptateursTest extends IntegrationPostgres implements ExpositionRepositoryContrat {

    @Autowired
    private ExpositionRepository expositions;

    @Autowired
    private ParametresExpositionRepository parametres;

    @Autowired
    private ExpositionLecture lecture;

    @Autowired
    private RepertoireExpositions repertoire;

    @Override
    public ExpositionRepository expositions() {
        return expositions;
    }

    @Override
    public ParametresExpositionRepository parametres() {
        return parametres;
    }

    @Override
    public ExpositionLecture lecture() {
        return lecture;
    }

    @Test
    void doitPublierLesExpositionsDuPatientCommenceesAvantLeMoment() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Exposition retiree = ExpositionFabrique.exposition(locataire, ExpositionFabrique.VENTILATEUR, LocalDateTime.parse("2026-03-01T08:00"));
        retiree.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-04T08:00")));
        expositions.ajouter(retiree);
        expositions.ajouter(ExpositionFabrique.exposition(locataire, ExpositionFabrique.VENTILATEUR, LocalDateTime.parse("2026-03-09T08:00")));
        String patient = retiree.declaration().patient().valeur().toString();

        // Act
        List<RepertoireExpositions.ExpositionObservee> observees = repertoire.commenceesAvant(locataire, patient,
                LocalDateTime.parse("2026-03-05T00:00"));

        // Assert
        assertThat(observees).singleElement().satisfies(exposition -> {
            assertThat(exposition.type()).isEqualTo(ExpositionFabrique.VENTILATEUR.valeur());
            assertThat(exposition.fin()).contains(LocalDateTime.parse("2026-03-04T08:00"));
        });
    }

    @Test
    void doitPublierLeCatalogueDesigneDuTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID catalogue = UUID.randomUUID();
        parametres.enregistrer(new ParametresExposition(locataire, Optional.of(new CatalogueRef(catalogue)),
                ParametresExposition.initiaux(locataire).denombrements()));

        // Act
        Optional<String> designe = repertoire.catalogueTypes(locataire);

        // Assert
        assertThat(designe).contains(catalogue.toString());
        assertThat(repertoire.catalogueTypes(new LocataireId(UUID.randomUUID()))).isEmpty();
    }
}
