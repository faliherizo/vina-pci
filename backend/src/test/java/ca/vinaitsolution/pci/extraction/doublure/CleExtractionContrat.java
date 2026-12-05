package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.application.vue.CleExtractionVue;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Emission;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Contrat du dépôt et de la lecture des clés d'extraction (ST-45), exécuté contre la doublure et contre PostgreSQL (LSP). */
public interface CleExtractionContrat {

    Instant UTILISEE = Instant.parse("2026-12-05T10:15:30Z");

    CleExtractionRepository depot();

    ClesExtractionLecture lecture();

    @Test
    default void doitRelireUneCleRevoqueeEtUtiliseeDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        CleExtraction cle = ExtractionFabrique.cle(locataire);
        depot().ajouter(cle);
        cle.consignerUtilisation(UTILISEE);
        cle.revoquer(ExtractionFabrique.ANALYSTE, UTILISEE.plusSeconds(60));

        // Act
        depot().mettreAJour(cle);

        // Assert
        assertThat(depot().charger(locataire, cle.id())).get().usingRecursiveComparison().isEqualTo(cle);
        assertThat(depot().charger(new LocataireId(UUID.randomUUID()), cle.id())).isEmpty();
    }

    @Test
    default void doitRefuserDeMettreAJourUneCleAbsente() {
        // Arrange
        CleExtraction absente = ExtractionFabrique.cle(new LocataireId(UUID.randomUUID()));

        // Act & Assert
        assertThatThrownBy(() -> depot().mettreAJour(absente)).isInstanceOf(CleExtractionIntrouvable.class);
    }

    @Test
    default void doitListerLesSeulesClesDeLaPersonneDeLaPlusRecenteALaPlusAncienne() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        CleExtraction ancienne = ExtractionFabrique.cle(locataire);
        CleExtraction recente = CleExtraction.emettre(new CleExtractionId(UUID.randomUUID()), new Emission(locataire,
                ExtractionFabrique.ANALYSTE, new LibelleCle("Tableau Power BI"), ExtractionFabrique.EMISE.plusSeconds(3600),
                ExtractionFabrique.ECHEANCE), ExtractionFabrique.EMPREINTE);
        depot().ajouter(ancienne);
        depot().ajouter(recente);
        depot().ajouter(ExtractionFabrique.cle(locataire, ExtractionFabrique.COLLEGUE));
        depot().ajouter(ExtractionFabrique.cle(new LocataireId(UUID.randomUUID())));

        // Act
        Page<CleExtractionVue> page = lecture().duProprietaire(locataire, ExtractionFabrique.ANALYSTE, new Pagination(1, 1));

        // Assert
        assertThat(page.total()).isEqualTo(2);
        assertThat(page.elements()).containsExactly(new CleExtractionVue(recente.id().valeur(), "Tableau Power BI",
                ExtractionFabrique.EMISE.plusSeconds(3600), ExtractionFabrique.ECHEANCE, Optional.empty(), Optional.empty()));
        assertThat(lecture().duProprietaire(locataire, ExtractionFabrique.ANALYSTE, new Pagination(2, 1)).elements())
                .extracting(CleExtractionVue::id).containsExactly(ancienne.id().valeur());
    }
}
