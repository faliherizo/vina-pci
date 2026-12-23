package ca.vinaitsolution.pci.surveillance.infrastructure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.surveillance.application.port.RepertoireCas;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.vue.CasDetailVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.EvaluationRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.EvaluationId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.TypeCritere;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceRepositoryContrat;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.EvaluationJpa;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat de la surveillance contre Spring Data JPA / Hibernate et PostgreSQL réel (ADR 0009). */
class SurveillanceAdaptateursTest extends IntegrationPostgres implements SurveillanceRepositoryContrat {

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

    @Autowired
    private RepertoireCas repertoire;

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

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void doitRelireUneEvaluationTraceeDansSonTenant(boolean estSatisfaite) {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        EvaluationId id = new EvaluationId(UUID.randomUUID());
        evaluations.ajouter(locataire, new Evaluation(id, new Evaluation.Application(new DefinitionId(UUID.randomUUID()), 1,
                new ResultatRef(UUID.randomUUID())), estSatisfaite, List.of(TypeCritere.ORGANISME, TypeCritere.DELAI_ADMISSION),
                Instant.parse("2026-03-02T13:00:00Z")));

        // Act
        EvaluationJpa relue = transactions.execute(statut -> {
            portee.appliquer(locataire);
            return entites.find(EvaluationJpa.class, id.valeur());
        });

        // Assert
        assertThat(relue).isNotNull();
        assertThat(relue.estSatisfaite()).isEqualTo(estSatisfaite);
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
        cas().ajouter(SurveillanceFabrique.declare(locataire, AcquisitionCas.NOSOCOMIALE));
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
        assertThat(totaux).containsExactly(2L, 1L, 0L, 0L);
    }

    @Test
    void doitRelireLaVersionDeLaDefinitionAppliqueeAvecLaDecisionDUnCasDetecte() {
        // Arrange
        Definition definition = SurveillanceFabrique.publiee(new LocataireId(UUID.randomUUID()), "sarm-decide",
                LocalDate.parse("2026-01-01"));
        definitions().ajouter(definition);
        Cas detecte = SurveillanceFabrique.detecte(definition.locataire(), definition.id());
        cas().ajouter(detecte);
        cas().mettreAJour(detecte, Optional.of(detecte.decider(SurveillanceFabrique.demande(SurveillanceFabrique.CONFIRME),
                SurveillanceFabrique.regles(), 0)));

        // Act
        Optional<CasDetailVue> detail = lecture.cas(detecte.locataire(), detecte.id());

        // Assert
        assertThat(detail).get().satisfies(lu -> assertThat(lu.decisions()).singleElement()
                .satisfies(decision -> assertThat(decision.numeroVersion()).contains(1)));
    }

    @Test
    void doitRelireUnCasEtSesDecisionsDansLOrdre() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);
        DecisionCas.Demande exclusion = SurveillanceFabrique.demande(SurveillanceFabrique.EXCLU);
        cas().mettreAJour(declare, Optional.of(declare.decider(exclusion, SurveillanceFabrique.regles(), 0)));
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
            assertThat(lu.decisions()).extracting(decision -> decision.id()).containsExactly(exclusion.id().valeur(), retour.id().valeur());
            assertThat(lu.decisions()).extracting(decision -> decision.decideLe()).containsExactly(exclusion.motivation().decideLe(),
                    exclusion.motivation().decideLe().plusSeconds(60));
            assertThat(lu.decisions()).extracting(decision -> decision.auteur()).containsOnly(exclusion.motivation().auteur().sujet());
        });
        assertThat(lecture.cas(new LocataireId(UUID.randomUUID()), declare.id())).isEmpty();
    }

    @Test
    void doitDireSiUnCasConcerneLePatientDansLeSeulTenant() {
        // Arrange
        Cas declare = SurveillanceFabrique.declare(new LocataireId(UUID.randomUUID()));
        cas().ajouter(declare);
        String casId = declare.id().valeur().toString();
        String patient = declare.identite().patient().valeur().toString();

        // Act
        boolean concerne = repertoire.concerne(declare.locataire(), casId, patient);

        // Assert
        assertThat(concerne).isTrue();
        assertThat(repertoire.concerne(declare.locataire(), casId, UUID.randomUUID().toString())).isFalse();
        assertThat(repertoire.concerne(new LocataireId(UUID.randomUUID()), casId, patient)).isFalse();
    }
}
