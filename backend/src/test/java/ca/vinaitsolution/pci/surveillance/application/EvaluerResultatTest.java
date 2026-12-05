package ca.vinaitsolution.pci.surveillance.application;

import ca.vinaitsolution.pci.patient.doublure.EquivalencesPatientsFixes;
import org.junit.jupiter.params.provider.CsvSource;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.port.HistoriqueResultats;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionsFixes;
import ca.vinaitsolution.pci.surveillance.application.commande.EvaluerResultatCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.AcquisitionCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.EvaluerResultatGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.FaitsResultatGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.requete.ListerCasRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.SimulerVersionRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.ListerCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.SimulerVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.vue.CasDetailVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.application.vue.SimulationVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.exception.DefinitionIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Critere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Criteres;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.TypeCritere;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Évaluation d'un résultat reçu, simulation et lecture des cas (ST-03, règles 3, 8, 9 ; CA-2, CA-3, CA-5, CA-6). */
class EvaluerResultatTest {

    private static final Instant MAINTENANT = Instant.parse("2026-03-15T13:00:00Z");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID patient = UUID.randomUUID();
    private final UUID sejour = UUID.randomUUID();
    private final UUID hull = UUID.randomUUID();
    private final SurveillanceMemoire memoire = new SurveillanceMemoire();
    private final VoisinsSurveillanceFixes voisins = new VoisinsSurveillanceFixes();
    private final ExpositionsFixes expositions = new ExpositionsFixes();
    private final FaitsResultatGestionnaire faits = new FaitsResultatGestionnaire(voisins, expositions);
    private final EvaluerResultatGestionnaire evaluation = new EvaluerResultatGestionnaire(memoire,
            new EvaluerResultatGestionnaire.Journal(memoire, memoire), faits,
            new EvaluerResultatGestionnaire.Services(UUID::randomUUID, horloge(), new AcquisitionCasGestionnaire(memoire, voisins)));
    private Definition definition;

    @BeforeEach
    void configurer() {
        definition = SurveillanceFabrique.publiee(locataire, "sarm-48h", LocalDate.parse("2026-01-01"));
        memoire.ajouter(definition);
        voisins.sejour(sejour, hull, SurveillanceFabrique.ADMISSION);
    }

    @Test
    void doitCreerUnCasCandidatPourUnSarmNosocomial() {
        // Arrange
        ResultatHistoriqueVue recu = resultat(72, Optional.of(sejour));

        // Act
        evaluation.traiter(new EvaluerResultatCommande(locataire, recu));

        // Assert
        assertThat(memoire.cas()).singleElement().satisfies(cas -> {
            assertThat(cas.identite().patient().valeur()).isEqualTo(patient);
            assertThat(cas.constat().installation()).contains(new InstallationRef(hull));
            assertThat(cas.constat().programme()).isEqualTo(SurveillanceFabrique.PROGRAMME);
            assertThat(cas.constat().debut()).isEqualTo(recu.preleveLe().toLocalDate());
            assertThat(cas.application()).contains(new Evaluation.Application(definition.id(), 1,
                    new ResultatRef(recu.resultat())));
            assertThat(cas.signalement().signaleLe()).isEqualTo(MAINTENANT);
            assertThat(cas.suivi()).isEqualTo(Cas.Suivi.INITIAL);
        });
        assertThat(memoire.evaluations()).singleElement().satisfies(trace -> {
            assertThat(trace.estSatisfaite()).isTrue();
            assertThat(trace.criteresSatisfaits()).containsExactly(TypeCritere.ORGANISME, TypeCritere.SPECIMEN,
                    TypeCritere.DELAI_ADMISSION);
        });
    }

    /** ST-03 bis, CA-4 : une définition PAV (ventilateur ≥ 48 h) crée un cas 3 jours après le début de la ventilation, pas 1 jour. */
    @ParameterizedTest(name = "prélevé {0} h après le début de la ventilation → {1} cas")
    @CsvSource({"72, 1", "24, 0"})
    void doitAppliquerLeCritereDExposition(long heures, int casAttendus) {
        // Arrange
        ValeurRef ventilateur = new ValeurRef(UUID.randomUUID());
        Definition pav = SurveillanceFabrique.definition(locataire, "pav-48h");
        pav.rediger(new Criteres(List.of(new Critere.Exposition(Set.of(ventilateur), 48, 48))), SurveillanceFabrique.AUTEURE);
        pav.publier(LocalDate.parse("2026-01-01"), SurveillanceFabrique.APPROBATRICE);
        memoire.ajouter(pav);
        expositions.ajouter(new RepertoireExpositions.ExpositionObservee(ventilateur.valeur(), SurveillanceFabrique.ADMISSION,
                Optional.empty()));
        ResultatHistoriqueVue recu = resultat(heures, Optional.of(sejour));

        // Act
        evaluation.traiter(new EvaluerResultatCommande(locataire, recu));

        // Assert
        assertThat(memoire.cas().stream().filter(cas -> cas.application().map(application -> application.definition().equals(pav.id()))
                .orElse(false))).hasSize(casAttendus);
    }

    @Test
    void doitTracerUneEvaluationNegativeSansCas() {
        // Act
        evaluation.traiter(new EvaluerResultatCommande(locataire, resultat(24, Optional.of(sejour))));

        // Assert
        assertThat(memoire.cas()).isEmpty();
        assertThat(memoire.evaluations()).singleElement().extracting(Evaluation::estSatisfaite).isEqualTo(false);
    }

    @Test
    void doitNeCreerQuUnCasPourUneCorrectionDuMemeResultat() {
        // Arrange
        ResultatHistoriqueVue recu = resultat(72, Optional.of(sejour));
        evaluation.traiter(new EvaluerResultatCommande(locataire, recu));

        // Act
        evaluation.traiter(new EvaluerResultatCommande(locataire, recu));

        // Assert
        assertThat(memoire.cas()).hasSize(1);
        assertThat(memoire.evaluations()).hasSize(2);
    }

    @Test
    void doitIgnorerUneDefinitionSansVersionEnVigueurALaDateDuPrelevement() {
        // Act
        evaluation.traiter(new EvaluerResultatCommande(locataire, new ResultatHistoriqueVue(UUID.randomUUID(), patient,
                Optional.of(sejour), SurveillanceFabrique.HEMOCULTURE.valeur(), List.of(SurveillanceFabrique.SARM.valeur()),
                LocalDateTime.parse("2025-12-31T10:00"))));

        // Assert
        assertThat(memoire.evaluations()).isEmpty();
    }

    @Test
    void doitEvaluerSansSejourConnuSansInstallation() {
        // Arrange
        Definition sansDelai = SurveillanceFabrique.definition(locataire, "sarm-tout");
        sansDelai.rediger(new Criteres(List.of(new Critere.Organisme(
                Set.of(SurveillanceFabrique.SARM)))), SurveillanceFabrique.AUTEURE);
        sansDelai.publier(LocalDate.parse("2026-01-01"), SurveillanceFabrique.APPROBATRICE);
        memoire.ajouter(sansDelai);

        // Act
        evaluation.traiter(new EvaluerResultatCommande(locataire, resultat(72, Optional.empty())));

        // Assert
        assertThat(memoire.cas()).singleElement().extracting(cas -> cas.constat().installation()).isEqualTo(Optional.empty());
    }

    @Test
    void doitSimulerUneVersionSansCreerDeCas() {
        // Arrange
        voisins.historique(resultat(72, Optional.of(sejour)));
        voisins.historique(resultat(24, Optional.of(sejour)));
        voisins.historique(resultat(96, Optional.empty()));
        SimulerVersionGestionnaire simulation = new SimulerVersionGestionnaire(memoire, voisins, faits, horloge());

        // Act
        SimulationVue vue = simulation.traiter(new SimulerVersionRequete(locataire, definition.id().valeur(), 1, 90));

        // Assert
        assertThat(vue).isEqualTo(new SimulationVue(3, 1, false));
        assertThat(memoire.cas()).isEmpty();
        assertThat(memoire.evaluations()).isEmpty();
    }

    @Test
    void doitSignalerUneSimulationTronquee() {
        // Arrange
        HistoriqueBorne borne = new HistoriqueBorne(resultat(72, Optional.of(sejour)));
        SimulerVersionGestionnaire simulation = new SimulerVersionGestionnaire(memoire, borne, faits, horloge());

        // Act
        SimulationVue vue = simulation.traiter(new SimulerVersionRequete(locataire, definition.id().valeur(), 1, 1));

        // Assert
        assertThat(vue.estTronquee()).isTrue();
        assertThat(borne.debut.get()).isEqualTo(LocalDateTime.parse("2026-03-15T00:00"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 91})
    void doitRefuserUnePeriodeDeSimulationHorsBornes(int jours) {
        // Arrange
        SimulerVersionGestionnaire simulation = new SimulerVersionGestionnaire(memoire, voisins, faits, horloge());
        SimulerVersionRequete requete = new SimulerVersionRequete(locataire, definition.id().valeur(), 1, jours);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> simulation.traiter(requete));
    }

    @Test
    void doitRefuserLaSimulationDUneVersionInconnue() {
        // Arrange
        SimulerVersionGestionnaire simulation = new SimulerVersionGestionnaire(memoire, voisins, faits, horloge());
        SimulerVersionRequete requete = new SimulerVersionRequete(locataire, definition.id().valeur(), 9, 30);

        // Act & Assert
        assertThatExceptionOfType(DefinitionIntrouvable.class).isThrownBy(() -> simulation.traiter(requete));
    }

    @Test
    void doitTransmettreLaPorteeEtLesDossiersReunisALaLecture() {
        // Arrange
        AtomicReference<SurveillanceLecture.FiltreCas> transmise = new AtomicReference<>();
        UUID choisi = UUID.randomUUID();
        UUID absorbe = UUID.randomUUID();
        ListerCasGestionnaire liste = new ListerCasGestionnaire(new LectureObservee(transmise), permission -> Optional.of(Set.of(hull)),
                new EquivalencesPatientsFixes().fusionner(locataire, choisi.toString(), absorbe.toString()));

        // Act
        liste.traiter(new ListerCasRequete(locataire, Optional.of(choisi), new Pagination(1, 20)));

        // Assert
        assertThat(transmise.get()).isEqualTo(new SurveillanceLecture.FiltreCas(Optional.of(Set.of(new InstallationRef(hull))),
                Optional.of(List.of(new PatientRef(choisi), new PatientRef(absorbe)))));
    }

    /** ST-17, règle 4 : le seuil du tenant fixe l'acquisition du cas détecté d'après l'admission du séjour du résultat. */
    @Test
    void doitQualifierLAcquisitionDuCasDetecte() {
        // Arrange
        ParametresSurveillance parametres = ParametresSurveillance.initiaux(locataire);
        parametres.fixerSeuilNosocomial(Optional.of(48));
        memoire.enregistrer(parametres);

        // Act
        evaluation.traiter(new EvaluerResultatCommande(locataire, resultat(72, Optional.of(sejour))));

        // Assert
        assertThat(memoire.cas()).singleElement().extracting(cas -> cas.constat().acquisition()).isEqualTo(AcquisitionCas.NOSOCOMIALE);
    }

    /** ST-16 b, règle 8 : le cas détecté conserve le séjour du résultat. */
    @Test
    void doitRattacherLeCasDetecteAuSejourDuResultat() {
        // Act
        evaluation.traiter(new EvaluerResultatCommande(locataire, resultat(72, Optional.of(sejour))));

        // Assert
        assertThat(memoire.cas()).singleElement().extracting(cas -> cas.constat().sejour()).isEqualTo(Optional.of(new SejourRef(sejour)));
    }

    @Test
    void doitTransmettreLeFiltreDAcquisition() {
        // Arrange
        AtomicReference<SurveillanceLecture.FiltreCas> transmise = new AtomicReference<>();
        ListerCasGestionnaire liste = new ListerCasGestionnaire(new LectureObservee(transmise), permission -> Optional.empty(),
                new EquivalencesPatientsFixes());

        // Act
        liste.traiter(new ListerCasRequete(locataire, Optional.empty(), new Pagination(1, 20), Optional.of("COMMUNAUTAIRE")));

        // Assert
        assertThat(transmise.get()).isEqualTo(new SurveillanceLecture.FiltreCas(Optional.empty(), Optional.empty(),
                Optional.of(AcquisitionCas.COMMUNAUTAIRE)));
    }

    @Test
    void doitRefuserUneAcquisitionInconnue() {
        // Arrange
        ListerCasGestionnaire liste = new ListerCasGestionnaire(new LectureObservee(new AtomicReference<>()), permission -> Optional.empty(),
                new EquivalencesPatientsFixes());
        ListerCasRequete requete = new ListerCasRequete(locataire, Optional.empty(), new Pagination(1, 20), Optional.of("AUTRE"));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> liste.traiter(requete))
                .satisfies(erreur -> assertThat(erreur.erreurs())
                        .containsExactly(new ErreurChamp("acquisition", "surveillance.cas.acquisition-inconnue")));
    }

    private ResultatHistoriqueVue resultat(long heuresApresAdmission, Optional<UUID> sejourDuResultat) {
        return new ResultatHistoriqueVue(UUID.randomUUID(), patient, sejourDuResultat, SurveillanceFabrique.HEMOCULTURE.valeur(),
                List.of(SurveillanceFabrique.SARM.valeur()), SurveillanceFabrique.ADMISSION.plusHours(heuresApresAdmission));
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return MAINTENANT;
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.parse("2026-03-15");
            }
        };
    }

    /** Historique qui rend exactement la borne de résultats : la simulation est alors signalée tronquée. */
    private static final class HistoriqueBorne implements HistoriqueResultats {

        private final ResultatHistoriqueVue modele;
        private final AtomicReference<LocalDateTime> debut = new AtomicReference<>();

        private HistoriqueBorne(ResultatHistoriqueVue modele) {
            this.modele = modele;
        }

        @Override
        public List<ResultatHistoriqueVue> prelevesEntre(LocataireId locataire, LocalDateTime debutPeriode, LocalDateTime fin,
                                                         int limite) {
            debut.set(debutPeriode);
            return Collections.nCopies(limite, modele);
        }

        @Override
        public Map<UUID, List<UUID>> organismes(LocataireId locataire, Set<UUID> resultats) {
            return Map.of();
        }
    }

    /** Lecture qui retient la portée reçue. */
    private record LectureObservee(AtomicReference<SurveillanceLecture.FiltreCas> transmise) implements SurveillanceLecture {

        @Override
        public List<DefinitionVue> definitions(LocataireId locataire) {
            return List.of();
        }

        @Override
        public Page<CasVue> cas(LocataireId locataire, FiltreCas filtre, Pagination pagination) {
            transmise.set(filtre);
            return new Page<>(List.of(), 1, 20, 0);
        }

        @Override
        public Optional<CasDetailVue> cas(LocataireId locataire, CasId cas) {
            return Optional.empty();
        }
    }
}
