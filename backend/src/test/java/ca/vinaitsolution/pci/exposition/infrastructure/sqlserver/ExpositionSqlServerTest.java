package ca.vinaitsolution.pci.exposition.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireDenominateurs;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeDenominateurVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denombrements;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ModeDenombrement;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat et lectures des expositions sur SQL Server (ST-70 d) : cumuls par type en HQL, ordre identique à PostgreSQL. */
class ExpositionSqlServerTest extends IntegrationSqlServer implements ExpositionRepositoryContrat {

    @Autowired
    private ExpositionRepository expositions;

    @Autowired
    private ParametresExpositionRepository parametres;

    @Autowired
    private ExpositionLecture lecture;

    @Autowired
    private RepertoireExpositions repertoire;

    @Autowired
    private RepertoireDenominateurs denominateurs;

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

    @Test
    void doitPublierLesDenominateursSelonLeModeDuTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        parametres.enregistrer(new ParametresExposition(locataire, Optional.of(new CatalogueRef(UUID.randomUUID())),
                new Denombrements(Map.of(ExpositionFabrique.INTERVENTION, ModeDenombrement.EVENEMENTS))));
        Exposition ventilation = ExpositionFabrique.exposition(locataire, ExpositionFabrique.VENTILATEUR, LocalDateTime.parse("2026-03-10T09:00"));
        ventilation.retirer(ExpositionFabrique.retrait(LocalDateTime.parse("2026-03-13T07:00")));
        expositions.ajouter(ventilation);
        expositions.ajouter(ExpositionFabrique.exposition(locataire, ExpositionFabrique.INTERVENTION, LocalDateTime.parse("2026-03-05T08:00")));
        PeriodeDenominateurVue mars = new PeriodeDenominateurVue(ExpositionFabrique.HULL.valeur().toString(), LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-31"));

        // Act
        long joursVentilateur = denominateurs.exposition(locataire, mars, ExpositionFabrique.VENTILATEUR.valeur().toString());

        // Assert
        assertThat(joursVentilateur).isEqualTo(3);
        assertThat(denominateurs.exposition(locataire, mars, ExpositionFabrique.INTERVENTION.valeur().toString())).isEqualTo(1);
        assertThat(denominateurs.exposition(locataire, mars, UUID.randomUUID().toString())).isZero();
        assertThat(denominateurs.patientsJours(locataire, mars)).isZero();
    }
}
