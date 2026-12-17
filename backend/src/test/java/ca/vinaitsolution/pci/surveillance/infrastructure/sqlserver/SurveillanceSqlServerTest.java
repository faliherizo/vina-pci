package ca.vinaitsolution.pci.surveillance.infrastructure.sqlserver;

import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.vue.CasDetailVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.domaine.port.EvaluationRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.EvaluationId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.TypeCritere;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.EvaluationJpa;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat et lectures de la surveillance (registre filtré, évaluations tracées) sur SQL Server (ST-70 d). */
class SurveillanceSqlServerTest extends IntegrationSqlServer implements SurveillanceRepositoryContrat {

    @Autowired
    private DefinitionRepository definitions;

    @Autowired
    private ParametresSurveillanceRepository parametres;

    @Autowired
    private CasRepository cas;

    @Override
    public DefinitionRepository definitions() {
        return definitions;
    }

    @Override
    public ParametresSurveillanceRepository parametres() {
        return parametres;
    }

    @Override
    public CasRepository cas() {
        return cas;
    }

    private static final Pagination PREMIERE = new Pagination(1, 20);

    @Autowired
    private SurveillanceLecture lecture;

    @Test
    void doitNeRienListerPourUnePorteeSansInstallation() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());

        // Act
        Page<CasVue> page = lecture.cas(locataire, new SurveillanceLecture.FiltreCas(Optional.of(Set.of()), Optional.empty()),
                new Pagination(1, 20));

        // Assert
        assertThat(page.elements()).isEmpty();
        assertThat(page.total()).isZero();
    }

    @Autowired
    private EvaluationRepository evaluations;

    @Autowired
    private EntityManager entites;

    @Autowired
    private PorteeLocataire portee;

    @Autowired
    private TransactionTemplate transactions;

    @Test
    void doitRelireUneEvaluationTraceeDansSonTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        EvaluationId id = new EvaluationId(UUID.randomUUID());
        evaluations.ajouter(locataire, new Evaluation(id, new Evaluation.Application(new DefinitionId(UUID.randomUUID()), 1,
                new ResultatRef(UUID.randomUUID())), true, List.of(TypeCritere.ORGANISME, TypeCritere.DELAI_ADMISSION),
                Instant.parse("2026-03-02T13:00:00Z")));

        // Act
        EvaluationJpa relue = transactions.execute(statut -> {
            portee.appliquer(locataire);
            return entites.find(EvaluationJpa.class, id.valeur());
        });

        // Assert
        assertThat(relue).isNotNull();
        assertThat(relue.estSatisfaite()).isTrue();
        assertThat(relue.criteresSatisfaits()).containsExactly("ORGANISME", "DELAI_ADMISSION");
    }

    @Test
    void doitFiltrerLeRegistreParPatientEtParInstallation() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Cas premier = SurveillanceFabrique.declare(locataire);
        Cas second = SurveillanceFabrique.declare(locataire);
        cas().ajouter(premier);
        cas().ajouter(second);
        List<PatientRef> patient = List.of(premier.identite().patient());
        Set<InstallationRef> hull = Set.of(SurveillanceFabrique.HULL);

        // Act
        List<Long> totaux = List.of(
                lecture.cas(locataire, new SurveillanceLecture.FiltreCas(Optional.empty(), Optional.empty()), PREMIERE).total(),
                lecture.cas(locataire, new SurveillanceLecture.FiltreCas(Optional.empty(), Optional.of(patient)), PREMIERE).total(),
                lecture.cas(locataire, new SurveillanceLecture.FiltreCas(Optional.of(hull), Optional.empty()), PREMIERE).total(),
                lecture.cas(locataire, new SurveillanceLecture.FiltreCas(Optional.of(hull), Optional.of(patient)), PREMIERE).total());

        // Assert
        assertThat(totaux).containsExactly(2L, 1L, 2L, 1L);
    }

    @Test
    void doitFiltrerLeRegistreParLesDossiersReunis() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Cas survivant = SurveillanceFabrique.declare(locataire);
        Cas absorbe = SurveillanceFabrique.declare(locataire);
        cas().ajouter(survivant);
        cas().ajouter(absorbe);
        cas().ajouter(SurveillanceFabrique.declare(locataire));
        List<PatientRef> dossiers = List.of(survivant.identite().patient(), absorbe.identite().patient());

        // Act
        Page<CasVue> page = lecture.cas(locataire, new SurveillanceLecture.FiltreCas(Optional.empty(), Optional.of(dossiers)), PREMIERE);

        // Assert
        assertThat(page.elements()).extracting(CasVue::patientId)
                .containsExactlyInAnyOrder(survivant.identite().patient().valeur(), absorbe.identite().patient().valeur());
    }

    @Test
    void doitFiltrerLeRegistreParAcquisition() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Cas nosocomial = SurveillanceFabrique.declare(locataire, AcquisitionCas.NOSOCOMIALE);
        cas().ajouter(nosocomial);
        cas().ajouter(SurveillanceFabrique.declare(locataire, AcquisitionCas.COMMUNAUTAIRE));
        cas().ajouter(SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()), AcquisitionCas.NOSOCOMIALE));
        Optional<AcquisitionCas> nosocomiale = Optional.of(AcquisitionCas.NOSOCOMIALE);
        Optional<Set<InstallationRef>> hull = Optional.of(Set.of(SurveillanceFabrique.HULL));
        Optional<Set<InstallationRef>> ailleurs = Optional.of(Set.of(new InstallationRef(UUID.randomUUID())));
        Optional<List<PatientRef>> patient = Optional.of(List.of(nosocomial.identite().patient()));

        // Act
        List<Long> totaux = List.of(
                lecture.cas(locataire, new SurveillanceLecture.FiltreCas(Optional.empty(), Optional.empty(), nosocomiale), PREMIERE).total(),
                lecture.cas(locataire, new SurveillanceLecture.FiltreCas(hull, patient, nosocomiale), PREMIERE).total(),
                lecture.cas(locataire, new SurveillanceLecture.FiltreCas(ailleurs, Optional.empty(), nosocomiale), PREMIERE).total(),
                lecture.cas(locataire, new SurveillanceLecture.FiltreCas(Optional.empty(), Optional.empty(),
                        Optional.of(AcquisitionCas.INDETERMINEE)), PREMIERE).total());

        // Assert
        assertThat(totaux).containsExactly(1L, 1L, 0L, 0L);
    }

    @Test
    void doitRelireUnCasEtSesDecisionsDansLOrdre() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);
        cas().mettreAJour(declare, Optional.of(declare.decider(SurveillanceFabrique.demande(SurveillanceFabrique.EXCLU),
                SurveillanceFabrique.regles(), 0)));
        DecisionCas.Demande retour = SurveillanceFabrique.demande(SurveillanceFabrique.A_VALIDER);
        cas().mettreAJour(declare, Optional.of(declare.decider(new DecisionCas.Demande(retour.id(), retour.arrivee(),
                new DecisionCas.Motivation(retour.motivation().motif(), retour.motivation().auteur(),
                        retour.motivation().decideLe().plusSeconds(60))), SurveillanceFabrique.regles(), 1)));

        // Act
        Optional<CasDetailVue> detail = lecture.cas(declare.locataire(), declare.id());

        // Assert
        assertThat(detail).get().satisfies(lu -> {
            assertThat(lu.cas().suivi().version()).isEqualTo(2);
            assertThat(lu.cas().origine().declarePar()).contains(SurveillanceFabrique.AUTEURE.sujet());
            assertThat(lu.decisions()).extracting(decision -> decision.transition().arriveeId())
                    .containsExactly(SurveillanceFabrique.EXCLU.valeur(), SurveillanceFabrique.A_VALIDER.valeur());
            assertThat(lu.decisions()).allSatisfy(decision -> assertThat(decision.numeroVersion()).isEmpty());
        });
        assertThat(lecture.cas(new LocataireId(UUID.randomUUID()), declare.id())).isEmpty();
    }

    /**
     * ADR 0068, tir de concurrence du 17 décembre 2026 : sept établissements d'un même tenant corrigent chacun leurs cas en même
     * temps. Hibernate écrit {@code UPDATE surveillance.cas … WHERE id = ?} ; sans index sur {@code id}, SQL Server parcourait la clé
     * primaire en verrouillant chaque ligne lue et deux corrections de cas différents s'interbloquaient. L'adaptateur est appelé
     * directement, hors de toute frontière de rejeu : aucun interblocage ne doit survenir, pas seulement être rejoué.
     */
    @Test
    void doitCorrigerEnParalleleLesCasDeSeptEtablissementsSansInterblocage() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        List<Cas> casDesEtablissements = declarerUnCasParEtablissement(locataire);

        // Act
        List<Throwable> echecs = corrigerEnParallele(casDesEtablissements);

        // Assert
        assertThat(echecs).isEmpty();
        assertThat(casDesEtablissements).allSatisfy(un -> assertThat(cas().charger(locataire, un.id())).get()
                .extracting(relu -> relu.suivi().version()).isEqualTo(CORRECTIONS));
    }

    private static final int ETABLISSEMENTS = 7;
    private static final int CORRECTIONS = 10;

    private List<Cas> declarerUnCasParEtablissement(LocataireId locataire) {
        List<Cas> declares = IntStream.range(0, ETABLISSEMENTS).mapToObj(rang -> SurveillanceFabrique.declare(locataire)).toList();
        declares.forEach(cas()::ajouter);
        return declares;
    }

    private List<Throwable> corrigerEnParallele(List<Cas> declares) {
        List<CompletableFuture<Void>> etablissements = declares.stream()
                .map(declare -> CompletableFuture.runAsync(() -> corrigerPlusieursFois(declare))).toList();
        return etablissements.stream().map(SurveillanceSqlServerTest::echec).flatMap(Optional::stream).toList();
    }

    private void corrigerPlusieursFois(Cas declare) {
        for (int version = 0; version < CORRECTIONS; version++) {
            Cas courant = cas().charger(declare.locataire(), declare.id()).orElseThrow();
            courant.corriger(SurveillanceFabrique.constat(LocalDate.parse("2026-02-01").plusDays(version)), version);
            cas().mettreAJour(courant, Optional.empty());
        }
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
