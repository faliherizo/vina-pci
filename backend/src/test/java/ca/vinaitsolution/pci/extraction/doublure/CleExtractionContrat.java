package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.application.vue.CleExtractionVue;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Emission;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Usage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du dépôt et de la lecture des clés d'extraction (ST-45), exécuté contre la doublure et contre PostgreSQL (LSP). */
public interface CleExtractionContrat {

    Instant UTILISEE = Instant.parse("2026-12-05T10:15:30Z");

    CleExtractionRepository depot();

    ClesExtractionLecture lecture();

    @Test
    default void doitRelireUneCleUtiliseeDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        CleExtraction cle = ExtractionFabrique.cle(locataire);
        depot().ajouter(cle);
        cle.consignerUtilisation(UTILISEE);

        // Act
        boolean estConsignee = depot().consignerUtilisation(cle);

        // Assert
        assertThat(estConsignee).isTrue();
        assertThat(depot().charger(locataire, cle.id())).get().usingRecursiveComparison().isEqualTo(cle);
        assertThat(depot().charger(new LocataireId(UUID.randomUUID()), cle.id())).isEmpty();
    }

    @Test
    default void doitRelireUneCleRevoquee() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        CleExtraction cle = ExtractionFabrique.cle(locataire);
        depot().ajouter(cle);
        cle.revoquer(ExtractionFabrique.ANALYSTE, UTILISEE);

        // Act
        boolean estRevoquee = depot().revoquer(cle);

        // Assert
        assertThat(estRevoquee).isTrue();
        assertThat(depot().charger(locataire, cle.id())).get().usingRecursiveComparison().isEqualTo(cle);
    }

    /** La vérification a lu la clé active, puis la révocation est enregistrée avant la consignation de l'utilisation (revue ST-45, B-1). */
    @Test
    default void doitNePasAnnulerUneRevocationParUneUtilisationConcurrente() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        CleExtraction cle = ExtractionFabrique.cle(locataire);
        depot().ajouter(cle);
        CleExtraction luePourVerifier = depot().charger(locataire, cle.id()).orElseThrow();
        CleExtraction luePourRevoquer = depot().charger(locataire, cle.id()).orElseThrow();
        luePourRevoquer.revoquer(ExtractionFabrique.ANALYSTE, UTILISEE);
        depot().revoquer(luePourRevoquer);
        luePourVerifier.consignerUtilisation(UTILISEE.plusSeconds(1));

        // Act
        boolean estConsignee = depot().consignerUtilisation(luePourVerifier);

        // Assert
        assertThat(estConsignee).isFalse();
        assertThat(depot().charger(locataire, cle.id())).get().extracting(CleExtraction::usage)
                .isEqualTo(new Usage(Optional.of(UTILISEE), Optional.empty()));
    }

    @Test
    default void doitGarderLaPremiereDeDeuxRevocationsConcurrentes() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        CleExtraction cle = ExtractionFabrique.cle(locataire);
        depot().ajouter(cle);
        CleExtraction premiere = depot().charger(locataire, cle.id()).orElseThrow();
        CleExtraction seconde = depot().charger(locataire, cle.id()).orElseThrow();
        premiere.revoquer(ExtractionFabrique.ANALYSTE, UTILISEE);
        depot().revoquer(premiere);
        seconde.revoquer(ExtractionFabrique.ANALYSTE, UTILISEE.plusSeconds(60));

        // Act
        boolean estRevoquee = depot().revoquer(seconde);

        // Assert
        assertThat(estRevoquee).isFalse();
        assertThat(depot().charger(locataire, cle.id()).orElseThrow().usage().revoqueeLe()).contains(UTILISEE);
    }

    @Test
    default void doitIgnorerUneCleAbsente() {
        // Arrange
        CleExtraction absente = ExtractionFabrique.cle(new LocataireId(UUID.randomUUID()));
        absente.consignerUtilisation(UTILISEE);

        // Act
        boolean estConsignee = depot().consignerUtilisation(absente);

        // Assert
        assertThat(estConsignee).isFalse();
    }

    @Test
    default void doitIgnorerLaRevocationDUneCleAbsente() {
        // Arrange
        CleExtraction absente = ExtractionFabrique.cle(new LocataireId(UUID.randomUUID()));
        absente.revoquer(ExtractionFabrique.ANALYSTE, UTILISEE);

        // Act
        boolean estRevoquee = depot().revoquer(absente);

        // Assert
        assertThat(estRevoquee).isFalse();
    }

    @Test
    default void doitCompterLesSeulesClesActivesDeLaPersonne() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        CleExtraction revoquee = ExtractionFabrique.cle(locataire);
        depot().ajouter(ExtractionFabrique.cle(locataire));
        depot().ajouter(revoquee);
        revoquee.revoquer(ExtractionFabrique.ANALYSTE, UTILISEE);
        depot().revoquer(revoquee);
        depot().ajouter(ExtractionFabrique.cle(locataire, ExtractionFabrique.COLLEGUE));
        depot().ajouter(ExtractionFabrique.cle(new LocataireId(UUID.randomUUID())));

        // Act
        long actives = depot().activesDe(locataire, ExtractionFabrique.ANALYSTE, UTILISEE);

        // Assert
        assertThat(actives).isEqualTo(1);
    }

    @Test
    default void doitNePlusCompterUneCleEchue() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        depot().ajouter(ExtractionFabrique.cle(locataire));

        // Act
        long actives = depot().activesDe(locataire, ExtractionFabrique.ANALYSTE, ExtractionFabrique.ECHEANCE);

        // Assert
        assertThat(actives).isZero();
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
