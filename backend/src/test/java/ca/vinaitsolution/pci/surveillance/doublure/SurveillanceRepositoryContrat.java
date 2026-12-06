package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CasIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CodeDefinitionDejaUtilise;
import ca.vinaitsolution.pci.surveillance.domaine.exception.VersionCasPerimee;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat des dépôts de la surveillance, exécuté contre la doublure et contre Spring Data JPA / Hibernate (LSP, ADR 0009). */
public interface SurveillanceRepositoryContrat {

    DefinitionRepository definitions();

    ParametresSurveillanceRepository parametres();

    CasRepository cas();

    @Test
    default void doitRelireUneDefinitionEtSesVersionsDansSonTenantSeulement() {
        // Arrange
        Definition definition = SurveillanceFabrique.publiee(new LocataireId(UUID.randomUUID()), "sarm-48h",
                LocalDate.parse("2026-01-01"));
        definition.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.APPROBATRICE);
        definitions().ajouter(definition);

        // Act
        Optional<Definition> relue = definitions().charger(definition.locataire(), definition.id());

        // Assert
        assertThat(relue).get().usingRecursiveComparison().isEqualTo(definition);
        assertThat(definitions().charger(new LocataireId(UUID.randomUUID()), definition.id())).isEmpty();
    }

    @Test
    default void doitRefuserUnCodeDejaUtiliseDansLeTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        definitions().ajouter(SurveillanceFabrique.definition(locataire, "erv"));
        Definition doublon = SurveillanceFabrique.definition(locataire, "erv");

        // Act & Assert
        assertThatExceptionOfType(CodeDefinitionDejaUtilise.class).isThrownBy(() -> definitions().ajouter(doublon));
    }

    @Test
    default void doitNeRendreQueLesDefinitionsPubliees() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Definition brouillon = SurveillanceFabrique.definition(locataire, "brouillon");
        brouillon.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);
        definitions().ajouter(brouillon);
        Definition publiee = SurveillanceFabrique.definition(locataire, "publiee");
        definitions().ajouter(publiee);
        publiee.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);
        publiee.publier(LocalDate.parse("2026-01-01"), SurveillanceFabrique.APPROBATRICE);
        definitions().mettreAJour(publiee);

        // Act
        List<Definition> publiees = definitions().publiees(locataire);

        // Assert
        assertThat(publiees).extracting(definition -> definition.identite().code().valeur()).containsExactly("publiee");
        assertThat(definitions().publiees(new LocataireId(UUID.randomUUID()))).isEmpty();
    }

    @Test
    default void doitRemplacerLaDesignationDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ParametresSurveillance courants = ParametresSurveillance.initiaux(locataire);
        courants.designer(Optional.of(new CatalogueRef(UUID.randomUUID())));
        parametres().enregistrer(courants);
        courants.designer(Optional.of(new CatalogueRef(UUID.randomUUID())));

        // Act
        parametres().enregistrer(courants);

        // Assert
        assertThat(parametres().charger(locataire)).usingRecursiveComparison().isEqualTo(courants);
        assertThat(parametres().charger(new LocataireId(UUID.randomUUID())).programmes()).isEmpty();
    }

    @Test
    default void doitConserverLeSeuilNosocomialDuTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ParametresSurveillance courants = ParametresSurveillance.initiaux(locataire);
        courants.fixerSeuilNosocomial(Optional.of(48));

        // Act
        parametres().enregistrer(courants);

        // Assert
        assertThat(parametres().charger(locataire).acquisition().seuilHeures()).contains(48);
        assertThat(parametres().charger(new LocataireId(UUID.randomUUID())).acquisition().seuilHeures()).isEmpty();
    }

    @Test
    default void doitConserverLAcquisitionDuCas() {
        // Arrange
        Cas nosocomial = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()), AcquisitionCas.NOSOCOMIALE);

        // Act
        cas().ajouter(nosocomial);

        // Assert
        assertThat(cas().charger(nosocomial.locataire(), nosocomial.id())).get()
                .extracting(relu -> relu.constat().acquisition()).isEqualTo(AcquisitionCas.NOSOCOMIALE);
    }

    @Test
    default void doitConserverLeSejourDuCas() {
        // Arrange
        SejourRef sejour = new SejourRef(UUID.randomUUID());
        Cas rattache = SurveillanceFabrique.declareAuSejour(new LocataireId(UUID.randomUUID()), sejour);

        // Act
        cas().ajouter(rattache);

        // Assert
        assertThat(cas().charger(rattache.locataire(), rattache.id())).get().extracting(relu -> relu.constat().sejour())
                .isEqualTo(Optional.of(sejour));
    }

    @Test
    default void doitSavoirQuUnCasExistePourLeResultatEtLaDefinition() {
        // Arrange
        Definition definition = SurveillanceFabrique.publiee(new LocataireId(UUID.randomUUID()), "sarm",
                LocalDate.parse("2026-01-01"));
        definitions().ajouter(definition);
        Cas detecte = SurveillanceFabrique.detecte(definition.locataire(), definition.id());
        cas().ajouter(detecte);
        ResultatRef resultat = detecte.application().orElseThrow().resultat();

        // Act
        boolean existe = cas().existe(definition.locataire(), definition.id(), resultat);

        // Assert
        assertThat(existe).isTrue();
        assertThat(cas().existe(definition.locataire(), definition.id(), new ResultatRef(UUID.randomUUID()))).isFalse();
        assertThat(cas().existe(new LocataireId(UUID.randomUUID()), definition.id(), resultat)).isFalse();
    }

    @Test
    default void doitRelireUnCasDetecteEtUnCasDeclareDansLeurTenantSeulement() {
        // Arrange
        Definition definition = SurveillanceFabrique.publiee(new LocataireId(UUID.randomUUID()), "erv-cas",
                LocalDate.parse("2026-01-01"));
        definitions().ajouter(definition);
        Cas detecte = SurveillanceFabrique.detecte(definition.locataire(), definition.id());
        Cas declare = SurveillanceFabrique.declare(definition.locataire());
        cas().ajouter(detecte);

        // Act
        cas().ajouter(declare);

        // Assert
        assertThat(cas().charger(definition.locataire(), detecte.id())).get().usingRecursiveComparison().isEqualTo(detecte);
        assertThat(cas().charger(definition.locataire(), declare.id())).get().usingRecursiveComparison().isEqualTo(declare);
        assertThat(cas().charger(new LocataireId(UUID.randomUUID()), declare.id())).isEmpty();
    }

    /** ST-49, R-10 : origine « reprise » (pilote, système source) et état historique relus tels quels. */
    @Test
    default void doitRelireUnCasReprisAvecSonOrigine() {
        // Arrange
        Cas repris = SurveillanceFabrique.repris(new LocataireId(UUID.randomUUID()));

        // Act
        cas().ajouter(repris);

        // Assert
        assertThat(cas().charger(repris.locataire(), repris.id())).get().usingRecursiveComparison().isEqualTo(repris);
    }

    /** ST-49, R-7 : doublon d'une reprise — même patient, même programme, même début, quelle que soit l'origine. */
    @Test
    default void doitReconnaitreUnCasDuMemePatientProgrammeEtDebut() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);

        // Act
        boolean existe = cas().existe(declare.locataire(), declare.identite().patient(), declare.constat().programme(),
                declare.constat().debut());

        // Assert
        assertThat(existe).isTrue();
    }

    @Test
    default void doitDistinguerUnAutreProgramme() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);

        // Act
        boolean existe = cas().existe(declare.locataire(), declare.identite().patient(), SurveillanceFabrique.SARM,
                declare.constat().debut());

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitDistinguerUnAutreDebut() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);

        // Act
        boolean existe = cas().existe(declare.locataire(), declare.identite().patient(), declare.constat().programme(),
                declare.constat().debut().plusDays(1));

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitDistinguerUnAutrePatient() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);

        // Act
        boolean existe = cas().existe(declare.locataire(), new PatientRef(UUID.randomUUID()), declare.constat().programme(),
                declare.constat().debut());

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitNeRienReconnaitreDansUnAutreTenant() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);

        // Act
        boolean existe = cas().existe(new LocataireId(UUID.randomUUID()), declare.identite().patient(), declare.constat().programme(),
                declare.constat().debut());

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitEnregistrerUneDecisionEtLaNouvelleVersion() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);
        DecisionCas decision = declare.decider(SurveillanceFabrique.demande(SurveillanceFabrique.CONFIRME),
                SurveillanceFabrique.regles(), 0);

        // Act
        cas().mettreAJour(declare, Optional.of(decision));

        // Assert
        assertThat(cas().charger(declare.locataire(), declare.id())).get().usingRecursiveComparison().isEqualTo(declare);
    }

    @Test
    default void doitRefuserUneEcriturePasseeApresUneAutre() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);
        Cas premiere = cas().charger(declare.locataire(), declare.id()).orElseThrow();
        Cas seconde = cas().charger(declare.locataire(), declare.id()).orElseThrow();
        cas().mettreAJour(premiere, Optional.of(premiere.decider(SurveillanceFabrique.demande(SurveillanceFabrique.EXCLU),
                SurveillanceFabrique.regles(), 0)));
        seconde.corriger(SurveillanceFabrique.constat(LocalDate.parse("2026-02-28")), 0);

        // Act & Assert
        assertThatExceptionOfType(VersionCasPerimee.class).isThrownBy(() -> cas().mettreAJour(seconde, Optional.empty()));
    }

    @Test
    default void doitRefuserLaMiseAJourDUnCasAbsentDuTenant() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        declare.corriger(SurveillanceFabrique.constat(LocalDate.parse("2026-02-28")), 0);

        // Act & Assert
        assertThatExceptionOfType(CasIntrouvable.class).isThrownBy(() -> cas().mettreAJour(declare, Optional.empty()));
    }

    @Test
    default void doitRelireLeWorkflowDuTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ParametresSurveillance courants = ParametresSurveillance.initiaux(locataire);
        courants.configurer(SurveillanceFabrique.workflow());

        // Act
        parametres().enregistrer(courants);

        // Assert
        assertThat(parametres().charger(locataire)).usingRecursiveComparison().isEqualTo(courants);
        assertThat(parametres().charger(new LocataireId(UUID.randomUUID())).workflow()).isEqualTo(WorkflowCas.vide());
    }
}
