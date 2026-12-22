package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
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
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat des agrégats des cas publiés à l'analytique (ST-08), exécuté sur PostgreSQL et SQL Server (ST-70 d) : programme, période
 * (bornes incluses), portée, états retenus (cas sans décision comptés à l'état initial du workflow), tenant, ordre identique.
 */
public interface StatistiquesCasContrat {

    LocalDate DEBUT = LocalDate.parse("2026-03-01");
    LocalDate FIN = LocalDate.parse("2026-03-31");

    CasRepository cas();

    ParametresSurveillanceRepository parametres();

    StatistiquesCas statistiques();

    DefinitionRepository definitions();

    /** Tenant préparé : workflow configuré, un cas confirmé et quatre autres, dont un hors période. */
    record Jeu(LocataireId locataire, Cas confirme, UUID gatineau, UUID programmes) {
    }

    default Jeu preparer() {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID gatineau = UUID.randomUUID();
        UUID programmes = UUID.randomUUID();
        ParametresSurveillance configures = ParametresSurveillance.initiaux(locataire);
        configures.designer(Optional.of(new CatalogueRef(programmes)));
        configures.configurer(SurveillanceFabrique.workflow());
        parametres().enregistrer(configures);
        Cas confirme = declarer(locataire, LocalDate.parse("2026-03-01"), Optional.of(SurveillanceFabrique.HULL.valeur()));
        Cas decide = cas().charger(locataire, confirme.id()).orElseThrow();
        cas().mettreAJour(decide, Optional.of(decide.decider(SurveillanceFabrique.demande(SurveillanceFabrique.CONFIRME),
                SurveillanceFabrique.regles(), decide.suivi().version())));
        declarer(locataire, LocalDate.parse("2026-03-31"), Optional.of(SurveillanceFabrique.HULL.valeur()));
        declarer(locataire, LocalDate.parse("2026-03-15"), Optional.of(gatineau));
        declarer(locataire, LocalDate.parse("2026-03-15"), Optional.empty());
        declarer(locataire, LocalDate.parse("2026-04-01"), Optional.of(SurveillanceFabrique.HULL.valeur()));
        return new Jeu(locataire, confirme, gatineau, programmes);
    }

    @Test
    default void doitCompterLesCasDuProgrammeSurLaPeriodeEtLaPortee() {
        // Arrange
        Jeu jeu = preparer();

        // Act
        long tous = statistiques().compter(jeu.locataire(), filtre(Optional.empty()), Set.of());

        // Assert
        assertThat(tous).isEqualTo(4);
        assertThat(statistiques().compter(jeu.locataire(), filtre(Optional.of(Set.of(SurveillanceFabrique.HULL.valeur()))), Set.of())).isEqualTo(2);
        assertThat(statistiques().compter(new LocataireId(UUID.randomUUID()), filtre(Optional.empty()), Set.of())).isZero();
        assertThat(statistiques().compter(jeu.locataire(), new FiltreStatistiquesVue(UUID.randomUUID(), Optional.empty(), DEBUT, FIN), Set.of()))
                .isZero();
    }

    @Test
    default void doitCompterLesCasSansDecisionAvecLEtatInitialSeulement() {
        // Arrange
        Jeu jeu = preparer();

        // Act
        long confirmes = statistiques().compter(jeu.locataire(), filtre(Optional.empty()), Set.of(SurveillanceFabrique.CONFIRME.valeur()));

        // Assert
        assertThat(confirmes).isEqualTo(1);
        assertThat(statistiques().compter(jeu.locataire(), filtre(Optional.empty()), Set.of(SurveillanceFabrique.A_VALIDER.valeur()))).isEqualTo(3);
        assertThat(statistiques().compter(jeu.locataire(), filtre(Optional.empty()), Set.of(SurveillanceFabrique.CONFIRME.valeur(),
                SurveillanceFabrique.A_VALIDER.valeur()))).isEqualTo(4);
    }

    @Test
    default void doitIgnorerLesCasSansDecisionQuandLeWorkflowNEstPasConfigure() {
        // Arrange
        Jeu jeu = preparer();
        parametres().enregistrer(ParametresSurveillance.initiaux(jeu.locataire()));

        // Act
        long retenus = statistiques().compter(jeu.locataire(), filtre(Optional.empty()), Set.of(SurveillanceFabrique.A_VALIDER.valeur()));

        // Assert
        assertThat(retenus).isZero();
    }

    @Test
    default void doitAgregerParJourEtParInstallation() {
        // Arrange
        Jeu jeu = preparer();

        // Act
        List<CompteJourVue> parJour = statistiques().parJour(jeu.locataire(), filtre(Optional.empty()));

        // Assert
        assertThat(parJour).containsExactly(new CompteJourVue(LocalDate.parse("2026-03-01"), 1), new CompteJourVue(LocalDate.parse("2026-03-15"), 2),
                new CompteJourVue(LocalDate.parse("2026-03-31"), 1));
        assertThat(statistiques().parInstallation(jeu.locataire(), filtre(Optional.empty()))).containsExactly(
                new CompteInstallationVue(SurveillanceFabrique.HULL.valeur(), 2), new CompteInstallationVue(jeu.gatineau(), 1));
    }

    @Test
    default void doitCompterLesCasParSejourEtRegrouperLesCasSansSejour() {
        // Arrange
        Jeu jeu = preparer();
        UUID sejour = UUID.randomUUID();
        rattacher(jeu.locataire(), LocalDate.parse("2026-03-02"), sejour);
        rattacher(jeu.locataire(), LocalDate.parse("2026-03-03"), sejour);

        // Act
        List<CompteSejourVue> parSejour = statistiques().parSejour(jeu.locataire(), filtre(Optional.of(Set.of(SurveillanceFabrique.HULL.valeur()))),
                Set.of());

        // Assert
        assertThat(parSejour).containsExactly(new CompteSejourVue(Optional.empty(), 2), new CompteSejourVue(Optional.of(sejour), 2));
    }

    @Test
    default void doitCompterLesCasParSejourEtParJourDeDebut() {
        // Arrange
        Jeu jeu = preparer();
        UUID sejour = UUID.randomUUID();
        rattacher(jeu.locataire(), LocalDate.parse("2026-03-02"), sejour);
        rattacher(jeu.locataire(), LocalDate.parse("2026-03-02"), sejour);
        rattacher(jeu.locataire(), LocalDate.parse("2026-03-03"), sejour);

        // Act
        List<CompteSejourJourVue> lignes = statistiques().parSejourEtJour(jeu.locataire(),
                filtre(Optional.of(Set.of(SurveillanceFabrique.HULL.valeur()))), Set.of());

        // Assert
        assertThat(lignes).containsExactlyInAnyOrder(new CompteSejourJourVue(Optional.of(sejour), LocalDate.parse("2026-03-02"), 2),
                new CompteSejourJourVue(Optional.of(sejour), LocalDate.parse("2026-03-03"), 1),
                new CompteSejourJourVue(Optional.empty(), LocalDate.parse("2026-03-01"), 1),
                new CompteSejourJourVue(Optional.empty(), LocalDate.parse("2026-03-31"), 1));
    }

    @Test
    default void doitListerLesCasAuxEtatsRetenusDansLaBorne() {
        // Arrange
        Jeu jeu = preparer();

        // Act
        List<CasListeVue> confirmes = statistiques().casRetenus(jeu.locataire(), filtre(Optional.empty()), Set.of(SurveillanceFabrique.CONFIRME.valeur()), 10);

        // Assert
        assertThat(confirmes).extracting(CasListeVue::casId).containsExactly(jeu.confirme().id().valeur());
        assertThat(statistiques().casRetenus(jeu.locataire(), filtre(Optional.empty()), Set.of(SurveillanceFabrique.A_VALIDER.valeur()), 10)).hasSize(3);
        assertThat(statistiques().casRetenus(jeu.locataire(), filtre(Optional.empty()), Set.of(), 2)).hasSize(2);
    }

    @Test
    default void doitRendreLeResultatDeclencheurDesSeulsCasDetectes() {
        // Arrange
        Jeu jeu = preparer();
        UUID resultat = UUID.randomUUID();
        Definition definition = SurveillanceFabrique.definition(jeu.locataire(), "bacteriemie-" + UUID.randomUUID().toString().substring(0, 8));
        definitions().ajouter(definition);
        Cas detecte = Cas.detecter(new Cas.Identite(new CasId(UUID.randomUUID()), jeu.locataire(), new PatientRef(UUID.randomUUID())),
                new ConstatCas(SurveillanceFabrique.PROGRAMME, Optional.of(SurveillanceFabrique.HULL), LocalDate.parse("2026-03-20")),
                new Evaluation.Application(definition.id(), 1, new ResultatRef(resultat)), SurveillanceFabrique.SIGNALE_LE);
        cas().ajouter(detecte);

        // Act
        List<CasResultatVue> lignes = statistiques().resultatsDeclencheurs(jeu.locataire(), filtre(Optional.empty()), Set.of(), 10);

        // Assert
        assertThat(lignes).contains(new CasResultatVue(detecte.id().valeur(), Optional.of(resultat)),
                new CasResultatVue(jeu.confirme().id().valeur(), Optional.empty()));
        assertThat(statistiques().resultatsDeclencheurs(jeu.locataire(), filtre(Optional.empty()), Set.of(SurveillanceFabrique.CONFIRME.valeur()), 10))
                .containsExactly(new CasResultatVue(jeu.confirme().id().valeur(), Optional.empty()));
    }

    @Test
    default void doitListerLesCasParDateDeDebutDansLaBorne() {
        // Arrange
        Jeu jeu = preparer();

        // Act
        List<CasListeVue> liste = statistiques().liste(jeu.locataire(), filtre(Optional.empty()), 2);

        // Assert
        assertThat(liste).hasSize(2).first().satisfies(ligne -> {
            assertThat(ligne.casId()).isEqualTo(jeu.confirme().id().valeur());
            assertThat(ligne.patientId()).isEqualTo(jeu.confirme().identite().patient().valeur());
            assertThat(ligne.installationId()).contains(SurveillanceFabrique.HULL.valeur());
            assertThat(ligne.etatId()).contains(SurveillanceFabrique.CONFIRME.valeur());
            assertThat(ligne.debut()).isEqualTo(DEBUT);
        });
        assertThat(liste.get(1).debut()).isEqualTo(LocalDate.parse("2026-03-15"));
    }

    @Test
    default void doitPublierLesCataloguesDesignes() {
        // Arrange
        Jeu jeu = preparer();

        // Act
        Optional<String> etats = statistiques().catalogueEtats(jeu.locataire());

        // Assert
        assertThat(etats).contains(SurveillanceFabrique.ETATS.valeur().toString());
        assertThat(statistiques().catalogueProgrammes(jeu.locataire())).contains(jeu.programmes().toString());
        assertThat(statistiques().catalogueProgrammes(new LocataireId(UUID.randomUUID()))).isEmpty();
        assertThat(statistiques().catalogueEtats(new LocataireId(UUID.randomUUID()))).isEmpty();
    }

    @Test
    default void doitDepartagerLesSejoursEtLesInstallationsAEgaliteParLeurIdentifiant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        List<UUID> identifiants = List.of(identifiant(5), identifiant(4), identifiant(3), identifiant(2), identifiant(1));
        identifiants.forEach(sejour -> rattacher(locataire, LocalDate.parse("2026-03-10"), sejour));
        identifiants.forEach(installation -> declarer(locataire, LocalDate.parse("2026-03-11"), Optional.of(installation)));

        // Act
        List<CompteSejourVue> parSejour = statistiques().parSejour(locataire, filtre(Optional.empty()), Set.of());

        // Assert
        assertThat(parSejour).extracting(CompteSejourVue::sejourId).containsExactly(Optional.empty(), Optional.of(identifiant(1)),
                Optional.of(identifiant(2)), Optional.of(identifiant(3)), Optional.of(identifiant(4)), Optional.of(identifiant(5)));
        assertThat(statistiques().parInstallation(locataire, filtre(Optional.empty()))).extracting(CompteInstallationVue::installationId)
                .containsExactly(SurveillanceFabrique.HULL.valeur(), identifiant(1), identifiant(2), identifiant(3), identifiant(4),
                        identifiant(5));
    }

    private static UUID identifiant(int rang) {
        return UUID.fromString("00000000-0000-4000-8000-00000000000" + rang);
    }

    private static FiltreStatistiquesVue filtre(Optional<Set<UUID>> installations) {
        return new FiltreStatistiquesVue(SurveillanceFabrique.PROGRAMME.valeur(), installations, DEBUT, FIN);
    }

    private void rattacher(LocataireId locataire, LocalDate debut, UUID sejour) {
        cas().ajouter(Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                new ConstatCas(SurveillanceFabrique.PROGRAMME, Optional.of(SurveillanceFabrique.HULL), debut, AcquisitionCas.INDETERMINEE,
                        Optional.of(new SejourRef(sejour))), SurveillanceFabrique.AUTEURE, SurveillanceFabrique.SIGNALE_LE));
    }

    private Cas declarer(LocataireId locataire, LocalDate debut, Optional<UUID> installation) {
        Cas declare = Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                new ConstatCas(SurveillanceFabrique.PROGRAMME, installation.map(InstallationRef::new), debut), SurveillanceFabrique.AUTEURE,
                SurveillanceFabrique.SIGNALE_LE);
        cas().ajouter(declare);
        return declare;
    }
}
