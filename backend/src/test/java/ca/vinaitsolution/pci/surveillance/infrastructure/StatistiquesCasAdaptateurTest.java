package ca.vinaitsolution.pci.surveillance.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteInstallationVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.application.vue.CasResultatVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Agrégats des cas publiés à l'analytique (ST-08) sur PostgreSQL réel : programme, période (bornes incluses), portée, états retenus
 * (cas sans décision comptés à l'état initial du workflow), tenant.
 */
class StatistiquesCasAdaptateurTest extends IntegrationPostgres {

    private static final LocalDate DEBUT = LocalDate.parse("2026-03-01");
    private static final LocalDate FIN = LocalDate.parse("2026-03-31");
    private static final UUID GATINEAU = UUID.randomUUID();

    @Autowired
    private CasRepository cas;

    @Autowired
    private ParametresSurveillanceRepository parametres;

    @Autowired
    private StatistiquesCas statistiques;

    @Autowired
    private DefinitionRepository definitions;

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private Cas confirme;

    @BeforeEach
    void declarerLesCas() {
        ParametresSurveillance configures = ParametresSurveillance.initiaux(locataire);
        configures.designer(Optional.of(new CatalogueRef(UUID.randomUUID())));
        configures.configurer(SurveillanceFabrique.workflow());
        parametres.enregistrer(configures);
        confirme = declarer(LocalDate.parse("2026-03-01"), Optional.of(SurveillanceFabrique.HULL.valeur()));
        Cas decide = cas.charger(locataire, confirme.id()).orElseThrow();
        cas.mettreAJour(decide, Optional.of(decide.decider(SurveillanceFabrique.demande(SurveillanceFabrique.CONFIRME),
                SurveillanceFabrique.regles(), decide.suivi().version())));
        declarer(LocalDate.parse("2026-03-31"), Optional.of(SurveillanceFabrique.HULL.valeur()));
        declarer(LocalDate.parse("2026-03-15"), Optional.of(GATINEAU));
        declarer(LocalDate.parse("2026-03-15"), Optional.empty());
        declarer(LocalDate.parse("2026-04-01"), Optional.of(SurveillanceFabrique.HULL.valeur()));
    }

    @Test
    void doitCompterLesCasDuProgrammeSurLaPeriodeEtLaPortee() {
        // Act
        long tous = statistiques.compter(locataire, filtre(Optional.empty()), Set.of());

        // Assert
        assertThat(tous).isEqualTo(4);
        assertThat(statistiques.compter(locataire, filtre(Optional.of(Set.of(SurveillanceFabrique.HULL.valeur()))), Set.of())).isEqualTo(2);
        assertThat(statistiques.compter(new LocataireId(UUID.randomUUID()), filtre(Optional.empty()), Set.of())).isZero();
        assertThat(statistiques.compter(locataire, new FiltreStatistiquesVue(UUID.randomUUID(), Optional.empty(), DEBUT, FIN), Set.of()))
                .isZero();
    }

    @Test
    void doitCompterLesCasSansDecisionAvecLEtatInitialSeulement() {
        // Act
        long confirmes = statistiques.compter(locataire, filtre(Optional.empty()), Set.of(SurveillanceFabrique.CONFIRME.valeur()));

        // Assert
        assertThat(confirmes).isEqualTo(1);
        assertThat(statistiques.compter(locataire, filtre(Optional.empty()), Set.of(SurveillanceFabrique.A_VALIDER.valeur()))).isEqualTo(3);
        assertThat(statistiques.compter(locataire, filtre(Optional.empty()), Set.of(SurveillanceFabrique.CONFIRME.valeur(),
                SurveillanceFabrique.A_VALIDER.valeur()))).isEqualTo(4);
    }

    @Test
    void doitIgnorerLesCasSansDecisionQuandLeWorkflowNEstPasConfigure() {
        // Arrange
        parametres.enregistrer(ParametresSurveillance.initiaux(locataire));

        // Act
        long retenus = statistiques.compter(locataire, filtre(Optional.empty()), Set.of(SurveillanceFabrique.A_VALIDER.valeur()));

        // Assert
        assertThat(retenus).isZero();
    }

    @Test
    void doitAgregerParJourEtParInstallation() {
        // Act
        List<CompteJourVue> parJour = statistiques.parJour(locataire, filtre(Optional.empty()));

        // Assert
        assertThat(parJour).containsExactly(new CompteJourVue(LocalDate.parse("2026-03-01"), 1), new CompteJourVue(LocalDate.parse("2026-03-15"), 2),
                new CompteJourVue(LocalDate.parse("2026-03-31"), 1));
        assertThat(statistiques.parInstallation(locataire, filtre(Optional.empty()))).containsExactly(
                new CompteInstallationVue(SurveillanceFabrique.HULL.valeur(), 2), new CompteInstallationVue(GATINEAU, 1));
    }

    @Test
    void doitCompterLesCasParSejourEtRegrouperLesCasSansSejour() {
        // Arrange
        UUID sejour = UUID.randomUUID();
        rattacher(LocalDate.parse("2026-03-02"), sejour);
        rattacher(LocalDate.parse("2026-03-03"), sejour);

        // Act
        List<CompteSejourVue> parSejour = statistiques.parSejour(locataire, filtre(Optional.of(Set.of(SurveillanceFabrique.HULL.valeur()))),
                Set.of());

        // Assert
        assertThat(parSejour).containsExactly(new CompteSejourVue(Optional.empty(), 2), new CompteSejourVue(Optional.of(sejour), 2));
    }

    @Test
    void doitCompterLesCasParSejourEtParJourDeDebut() {
        // Arrange
        UUID sejour = UUID.randomUUID();
        rattacher(LocalDate.parse("2026-03-02"), sejour);
        rattacher(LocalDate.parse("2026-03-02"), sejour);
        rattacher(LocalDate.parse("2026-03-03"), sejour);

        // Act
        List<CompteSejourJourVue> lignes = statistiques.parSejourEtJour(locataire,
                filtre(Optional.of(Set.of(SurveillanceFabrique.HULL.valeur()))), Set.of());

        // Assert
        assertThat(lignes).containsExactlyInAnyOrder(new CompteSejourJourVue(Optional.of(sejour), LocalDate.parse("2026-03-02"), 2),
                new CompteSejourJourVue(Optional.of(sejour), LocalDate.parse("2026-03-03"), 1),
                new CompteSejourJourVue(Optional.empty(), LocalDate.parse("2026-03-01"), 1),
                new CompteSejourJourVue(Optional.empty(), LocalDate.parse("2026-03-31"), 1));
    }

    @Test
    void doitListerLesCasAuxEtatsRetenusDansLaBorne() {
        // Act
        List<CasListeVue> confirmes = statistiques.casRetenus(locataire, filtre(Optional.empty()), Set.of(SurveillanceFabrique.CONFIRME.valeur()), 10);

        // Assert
        assertThat(confirmes).extracting(CasListeVue::casId).containsExactly(confirme.id().valeur());
        assertThat(statistiques.casRetenus(locataire, filtre(Optional.empty()), Set.of(SurveillanceFabrique.A_VALIDER.valeur()), 10)).hasSize(3);
        assertThat(statistiques.casRetenus(locataire, filtre(Optional.empty()), Set.of(), 2)).hasSize(2);
    }

    @Test
    void doitRendreLeResultatDeclencheurDesSeulsCasDetectes() {
        // Arrange
        UUID resultat = UUID.randomUUID();
        Definition definition = SurveillanceFabrique.definition(locataire, "bacteriemie-" + UUID.randomUUID().toString().substring(0, 8));
        definitions.ajouter(definition);
        Cas detecte = Cas.detecter(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                new ConstatCas(SurveillanceFabrique.PROGRAMME, Optional.of(SurveillanceFabrique.HULL), LocalDate.parse("2026-03-20")),
                new Evaluation.Application(definition.id(), 1, new ResultatRef(resultat)), SurveillanceFabrique.SIGNALE_LE);
        cas.ajouter(detecte);

        // Act
        List<CasResultatVue> lignes = statistiques.resultatsDeclencheurs(locataire, filtre(Optional.empty()), Set.of(), 10);

        // Assert
        assertThat(lignes).contains(new CasResultatVue(detecte.id().valeur(), Optional.of(resultat)),
                new CasResultatVue(confirme.id().valeur(), Optional.empty()));
        assertThat(statistiques.resultatsDeclencheurs(locataire, filtre(Optional.empty()), Set.of(SurveillanceFabrique.CONFIRME.valeur()), 10))
                .containsExactly(new CasResultatVue(confirme.id().valeur(), Optional.empty()));
    }

    @Test
    void doitListerLesCasParDateDeDebutDansLaBorne() {
        // Act
        List<CasListeVue> liste = statistiques.liste(locataire, filtre(Optional.empty()), 2);

        // Assert
        assertThat(liste).hasSize(2).first().satisfies(ligne -> {
            assertThat(ligne.casId()).isEqualTo(confirme.id().valeur());
            assertThat(ligne.patientId()).isEqualTo(confirme.identite().patient().valeur());
            assertThat(ligne.installationId()).contains(SurveillanceFabrique.HULL.valeur());
            assertThat(ligne.etatId()).contains(SurveillanceFabrique.CONFIRME.valeur());
            assertThat(ligne.debut()).isEqualTo(DEBUT);
        });
        assertThat(liste.get(1).debut()).isEqualTo(LocalDate.parse("2026-03-15"));
    }

    @Test
    void doitPublierLesCataloguesDesignes() {
        // Act
        Optional<String> etats = statistiques.catalogueEtats(locataire);

        // Assert
        assertThat(etats).contains(SurveillanceFabrique.ETATS.valeur().toString());
        assertThat(statistiques.catalogueProgrammes(locataire)).isPresent();
        assertThat(statistiques.catalogueProgrammes(new LocataireId(UUID.randomUUID()))).isEmpty();
        assertThat(statistiques.catalogueEtats(new LocataireId(UUID.randomUUID()))).isEmpty();
    }

    private static FiltreStatistiquesVue filtre(Optional<Set<UUID>> installations) {
        return new FiltreStatistiquesVue(SurveillanceFabrique.PROGRAMME.valeur(), installations, DEBUT, FIN);
    }

    private void rattacher(LocalDate debut, UUID sejour) {
        cas.ajouter(Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                new ConstatCas(SurveillanceFabrique.PROGRAMME, Optional.of(SurveillanceFabrique.HULL), debut, AcquisitionCas.INDETERMINEE,
                        Optional.of(new SejourRef(sejour))), SurveillanceFabrique.AUTEURE, SurveillanceFabrique.SIGNALE_LE));
    }

    private Cas declarer(LocalDate debut, Optional<UUID> installation) {
        Cas declare = Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                new ConstatCas(SurveillanceFabrique.PROGRAMME, installation.map(InstallationRef::new), debut), SurveillanceFabrique.AUTEURE,
                SurveillanceFabrique.SIGNALE_LE);
        cas.ajouter(declare);
        return declare;
    }
}
